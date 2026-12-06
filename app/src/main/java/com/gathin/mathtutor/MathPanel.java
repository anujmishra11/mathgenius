package com.gathin.mathtutor;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * Full-screen D-pad TV interface for Math Genius (Math Kangaroo Grade 2).
 * Features: Gear Settings modal, animated open-notebook backdrop, Fruit Tree & My Fruit Book
 * progression (1 fruit per 10 solved Qs up to 25 fruits), Exam Skip + Grade-2 pre-submit review,
 * responsive 1-row/2-row 5-choice layout, and post-answer visual explanations.
 */
final class MathPanel extends FrameLayout {

    private static final int STATE_HOME = 0;
    private static final int STATE_QUIZ = 1;
    private static final int STATE_RESULT = 2;
    private static final int STATE_WELCOME = 3;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Random rng = new Random();
    private TextToSpeech tts;
    private boolean ttsReady = false;

    private int uiState = STATE_HOME;
    private final List<TextView> scaledViews = new ArrayList<>();
    private final List<Integer> scaledBaseSp = new ArrayList<>();

    // Welcome (TV Idle Hook) views
    private LinearLayout welcomeLayer;
    private MascotView welcomeMascot;
    private TextView welcomeTitle;
    private TextView welcomeStageText;
    private TextView welcomeQuestList;
    private TextView welcomeStartBtn;
    private TextView welcomeMenusBtn;

    // Home views
    private NotebookBackdropView notebookBackdrop;
    private LinearLayout homeLayer;
    private TextView homeDragonBtn;
    private TextView fruitBadge;
    private TextView homeQuestBtn;
    private LinearLayout homeAstyBtn;
    private TextView homeGearBtn;
    private TextView examLbl;
    private final WorldCardView[] worldCards = new WorldCardView[6];
    private final TextView[] examBtns = new TextView[5]; // 4 Full Exams + 1 Quick 15m
    private LinearLayout resumeRow;
    private TextView resumeExamBtn;
    private TextView resetSavedExamBtn;
    private TextView lockNoticeBanner;

    // Quiz views
    private LinearLayout quizLayer;
    private MascotView quizMascot;
    private TextView quizHeaderInfo;
    private TextView quizPointsBadge;
    private TextView quizFruitBadge;
    private TextView quizTimerText;
    private TextView quizGearBtn;
    private TextView quizExitBtn;
    private MathDiagramView diagramView;
    private TextView promptView;
    private TextView readAgainBtn;
    private TextView hint1Btn;
    private TextView hint2Btn;
    private TextView skipBtn;
    private TextView submitExamBtn;
    private TextView hintBox;
    private LinearLayout choiceRow1;
    private LinearLayout choiceRow2;
    private final TextView[] choiceBtns = new TextView[5];
    private LinearLayout explainCard;
    private TextView explainTitle;
    private MathDiagramView explainDiagramView;
    private TextView explainBody;
    private TextView nextBtn;

    // Result views
    private LinearLayout resultLayer;
    private MascotView resMascot;
    private FruitTreeView resFruitTree;
    private TextView resTitle;
    private TextView resScore;
    private TextView resFruitBanner;
    private TextView resBreakdown;
    private TextView resReviewBtn;
    private TextView resAgainBtn;
    private TextView resHomeBtn;

    private ParticleView particleView;

    // Overlays: Settings Modal, Fruit Book Modal, Pre-Submit Skip Review Modal
    private FrameLayout settingsOverlay;
    private TextView setTtsBtn;
    private TextView setSfxBtn;
    private TextView setVoiceStyleBtn;
    private TextView setExamTimeBtn;
    private TextView setDecBtn;
    private TextView setIncBtn;
    private TextView setConditionsBtn;
    private TextView setMotionBtn;
    private TextView setFruitBookBtn;
    private TextView setCloseBtn;

    private FrameLayout fruitOverlay;
    private FruitTreeView fruitTreeView;
    private TextView fruitSummaryText;
    private TextView fruitStreakText;
    private TextView fruitDetailText;
    private LinearLayout fruitGridContainer;
    private TextView fruitCloseBtn;

    private FrameLayout examReviewOverlay;
    private TextView examReviewTitle;
    private TextView examReviewMsg;
    private LinearLayout examSkippedRow;
    private TextView examBackBtn;
    private TextView examSubmitAnywayBtn;

    private FrameLayout mysteryOverlay;
    private TextView mysteryEmoji;
    private TextView mysteryTitle;
    private TextView mysteryDesc;
    private TextView mysteryActionBtn;
    private boolean mysteryOpened = false;

    private FrameLayout aboutOverlay;
    private TextView aboutCloseBtn;

    // Session state
    private boolean isExamMode = false;
    private boolean isReviewMode = false;
    private boolean isDailyAdventure = false;
    private int currentTopic = 0;
    private int currentExamIdx = -1; // 0..3 full, 4 sprint
    private List<MathQuestion> sessionQs = new ArrayList<>();
    private final List<MathQuestion> missedQs = new ArrayList<>();
    private int[] examAnswers = new int[0];
    private int qIdx = 0;
    private int earnedPoints = 0;
    private int maxPoints = 0;
    private int c3Hit = 0, c4Hit = 0, c5Hit = 0;
    private int c3Tot = 0, c4Tot = 0, c5Tot = 0;
    private int remainingSec = 0;
    private boolean answeredCurrent = false;
    private int sessionStartSolved = 0;

    private final Runnable timerTick = new Runnable() {
        @Override
        public void run() {
            if (uiState != STATE_QUIZ || !isExamMode || isReviewMode) return;
            remainingSec--;
            updateTimerLabel();
            if (remainingSec <= 0) {
                finalizeExamAndShowResult();
                return;
            }
            handler.postDelayed(this, 1000L);
        }
    };

    MathPanel(Context context) {
        super(context);
        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF0E211C, 0xFF15322A, 0xFF0A1915}
        );
        setBackground(bg);

        tts = new TextToSpeech(context.getApplicationContext(), status -> {
            if (status == TextToSpeech.SUCCESS) {
                ttsReady = true;
                applyVoicePreset();
            }
        });

        notebookBackdrop = new NotebookBackdropView(context);
        welcomeLayer = buildWelcomeLayer(context);
        homeLayer = buildHomeLayer(context);
        quizLayer = buildQuizLayer(context);
        resultLayer = buildResultLayer(context);
        settingsOverlay = buildSettingsOverlay(context);
        fruitOverlay = buildFruitOverlay(context);
        examReviewOverlay = buildExamReviewOverlay(context);
        mysteryOverlay = buildMysteryOverlay(context);
        aboutOverlay = buildAboutOverlay(context);
        particleView = new ParticleView(context);

        addView(notebookBackdrop, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        addView(welcomeLayer, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        addView(homeLayer, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        addView(quizLayer, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        addView(resultLayer, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        addView(settingsOverlay, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        addView(fruitOverlay, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        addView(examReviewOverlay, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        addView(mysteryOverlay, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        addView(aboutOverlay, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        addView(particleView, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

        setClipChildren(false);
        setClipToPadding(false);

        showWelcome();
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        if (event.getKeyCode() == KeyEvent.KEYCODE_BACK && event.getAction() == KeyEvent.ACTION_UP) {
            if (aboutOverlay.getVisibility() == View.VISIBLE) {
                closeAbout();
                return true;
            }
            if (mysteryOverlay.getVisibility() == View.VISIBLE) {
                mysteryOverlay.setVisibility(View.GONE);
                return true;
            }
            if (settingsOverlay.getVisibility() == View.VISIBLE) {
                closeSettings();
                return true;
            }
            if (fruitOverlay.getVisibility() == View.VISIBLE) {
                closeFruitBook();
                return true;
            }
            if (examReviewOverlay.getVisibility() == View.VISIBLE) {
                closeExamReviewOverlay();
                return true;
            }
            if (uiState == STATE_QUIZ || uiState == STATE_RESULT) {
                showHome();
                return true;
            }
            if (uiState == STATE_HOME) {
                showWelcome();
                return true;
            }
        }
        return super.dispatchKeyEvent(event);
    }

    // -------------------------------------------------------------------------
    // TV WELCOME / IDLE HOOK LAYER
    // -------------------------------------------------------------------------
    private LinearLayout buildWelcomeLayer(Context c) {
        LinearLayout root = new LinearLayout(c);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setClipChildren(false);
        root.setClipToPadding(false);
        root.setPadding(dp(48), dp(28), dp(48), dp(28));

        LinearLayout card = new LinearLayout(c);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setClipChildren(false);
        card.setClipToPadding(false);
        card.setPadding(dp(34), dp(28), dp(34), dp(28));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xEE132A23);
        bg.setCornerRadius(dp(22));
        bg.setStroke(dp(2), 0x88FBBF24);
        card.setBackground(bg);

        welcomeMascot = new MascotView(c);
        card.addView(welcomeMascot, new LinearLayout.LayoutParams(dp(200), dp(220)));
        addSpacer(card, 24);

        LinearLayout right = new LinearLayout(c);
        right.setOrientation(LinearLayout.VERTICAL);
        right.setClipChildren(false);
        right.setClipToPadding(false);

        welcomeTitle = makeText(26, 0xFFFAF7F0, true);
        welcomeTitle.setTypeface(Typeface.create("serif", Typeface.BOLD));
        right.addView(welcomeTitle);

        welcomeStageText = makeText(14, 0xFF34D399, true);
        welcomeStageText.setPadding(0, dp(4), 0, dp(12));
        right.addView(welcomeStageText);

        welcomeQuestList = makeText(14, 0xFFE2E8F0, false);
        welcomeQuestList.setSingleLine(false);
        welcomeQuestList.setPadding(dp(14), dp(12), dp(14), dp(12));
        GradientDrawable qbg = new GradientDrawable();
        qbg.setColor(0x22FFFFFF);
        qbg.setCornerRadius(dp(12));
        qbg.setStroke(dp(1), 0x33FFFFFF);
        welcomeQuestList.setBackground(qbg);
        LinearLayout.LayoutParams qlp = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        qlp.bottomMargin = dp(18);
        right.addView(welcomeQuestList, qlp);

        LinearLayout btns = new LinearLayout(c);
        btns.setOrientation(LinearLayout.HORIZONTAL);
        btns.setClipChildren(false);
        btns.setClipToPadding(false);
        welcomeStartBtn = makePrimaryPill("▶ Continue Adventure", v -> startDailyAdventure());
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        slp.rightMargin = dp(12);
        btns.addView(welcomeStartBtn, slp);

        welcomeMenusBtn = makePill("All Topics & Exams", v -> showHome());
        btns.addView(welcomeMenusBtn);
        right.addView(btns);

        card.addView(right, new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
        root.addView(card, new LinearLayout.LayoutParams(dp(780), LayoutParams.WRAP_CONTENT));
        return root;
    }

    // -------------------------------------------------------------------------
    // HOME LAYER
    // -------------------------------------------------------------------------
    private LinearLayout buildHomeLayer(Context c) {
        LinearLayout root = new LinearLayout(c);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setClipChildren(false);
        root.setClipToPadding(false);
        root.setPadding(dp(44), dp(26), dp(44), dp(22));

        // Clean Top Bar: Brand + Grade Badge + Fruit Book Pill + Gear Settings
        LinearLayout top = new LinearLayout(c);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setClipChildren(false);
        top.setClipToPadding(false);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(0, 0, 0, dp(16));

        TextView brand = makeText(25, 0xFFFAF7F0, true);
        brand.setTypeface(Typeface.create("serif", Typeface.BOLD));
        brand.setLetterSpacing(0.02f);
        brand.setText("🦘 Math Genius");
        top.addView(brand);

        addSpacer(top, 12);
        TextView gradeBadge = makeText(12, 0xFF94E2CD, true);
        gradeBadge.setText(GradeConfig.getActive().label);
        gradeBadge.setPadding(dp(10), dp(4), dp(10), dp(4));
        GradientDrawable gbg = new GradientDrawable();
        gbg.setCornerRadius(dp(10));
        gbg.setColor(0x2234D399);
        gbg.setStroke(dp(1), 0x6634D399);
        gradeBadge.setBackground(gbg);
        top.addView(gradeBadge);

        addSpacer(top, 10);
        homeDragonBtn = makePill("", v -> showWelcome());
        top.addView(homeDragonBtn);

        addSpacer(top, 8);
        fruitBadge = makePill("", v -> openFruitBook());
        top.addView(fruitBadge);

        addSpacer(top, 8);
        homeQuestBtn = makePrimaryPill("", v -> startDailyAdventure());
        top.addView(homeQuestBtn);

        View flex = new View(c);
        top.addView(flex, new LinearLayout.LayoutParams(0, 1, 1f));

        homeAstyBtn = buildAstyBadgeButton(c, v -> openAbout());
        top.addView(homeAstyBtn);
        addSpacer(top, 8);

        homeGearBtn = makePill("⚙️ Settings", v -> openSettings());
        top.addView(homeGearBtn);

        root.addView(top, new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        // Practice Worlds (3x2 Kingdom Destinations)
        TextView pracLbl = makeText(12, 0xFFA7C4BC, true);
        pracLbl.setLetterSpacing(0.06f);
        pracLbl.setText("EXPLORE MATH WORLDS (" + GradeConfig.getActive().label.toUpperCase(Locale.US) + ")");
        pracLbl.setPadding(0, 0, 0, dp(8));
        root.addView(pracLbl);

        for (int r = 0; r < 2; r++) {
            LinearLayout row = new LinearLayout(c);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setClipChildren(false);
            row.setClipToPadding(false);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
            rlp.bottomMargin = dp(12);

            for (int col = 0; col < 3; col++) {
                final int topic = r * 3 + col;
                WorldCardView card = new WorldCardView(c, topic);
                card.setElevation(dp(5));
                card.setOnFocusChangeListener((v, hasFocus) -> {
                    card.setCardFocused(hasFocus);
                    animateFocus(card, hasFocus);
                });
                card.setOnClickListener(v -> startPractice(topic));

                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, dp(104), 1f);
                if (col < 2) clp.rightMargin = dp(12);
                row.addView(card, clp);
                worldCards[topic] = card;
            }
            root.addView(row, rlp);
        }

        // Mock Exams & Quick Sprint Section
        examLbl = makeText(12, 0xFFA7C4BC, true);
        examLbl.setLetterSpacing(0.06f);
        examLbl.setPadding(0, dp(6), 0, dp(8));
        root.addView(examLbl);

        LinearLayout examRow = new LinearLayout(c);
        examRow.setOrientation(LinearLayout.HORIZONTAL);
        examRow.setClipChildren(false);
        examRow.setClipToPadding(false);
        for (int i = 0; i < 5; i++) {
            final int eIdx = i;
            TextView eb = makePill("", v -> startExam(eIdx));
            eb.setGravity(Gravity.CENTER);
            eb.setPadding(dp(10), dp(6), dp(10), dp(6));
            LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(0, dp(54), 1f);
            if (i < 4) elp.rightMargin = dp(10);
            examRow.addView(eb, elp);
            examBtns[i] = eb;
        }
        root.addView(examRow, new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        resumeRow = new LinearLayout(c);
        resumeRow.setOrientation(LinearLayout.HORIZONTAL);
        resumeRow.setClipChildren(false);
        resumeRow.setClipToPadding(false);
        resumeRow.setVisibility(View.GONE);

        resumeExamBtn = makePrimaryPill("", v -> resumeSavedExam());
        resumeExamBtn.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams rblp = new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
        rblp.rightMargin = dp(10);
        resumeRow.addView(resumeExamBtn, rblp);

        resetSavedExamBtn = makePill("✕ Reset", v -> {
            SessionManager.clearSavedExam(getContext());
            resumeRow.setVisibility(View.GONE);
            examBtns[4].post(examBtns[4]::requestFocus);
        });
        resetSavedExamBtn.setGravity(Gravity.CENTER);
        resumeRow.addView(resetSavedExamBtn, new LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.MATCH_PARENT));

        LinearLayout.LayoutParams relp = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        relp.topMargin = dp(8);
        root.addView(resumeRow, relp);

        lockNoticeBanner = makeText(13, 0xFFFDE68A, true);
        lockNoticeBanner.setGravity(Gravity.CENTER);
        lockNoticeBanner.setPadding(dp(14), dp(7), dp(14), dp(7));
        GradientDrawable lbg = new GradientDrawable();
        lbg.setCornerRadius(dp(10));
        lbg.setColor(0x33F59E0B);
        lbg.setStroke(dp(1), 0x88F59E0B);
        lockNoticeBanner.setBackground(lbg);
        lockNoticeBanner.setVisibility(View.GONE);
        LinearLayout.LayoutParams lblp = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        lblp.topMargin = dp(10);
        root.addView(lockNoticeBanner, lblp);
        return root;
    }

    // -------------------------------------------------------------------------
    // QUIZ / EXAM LAYER
    // -------------------------------------------------------------------------
    private LinearLayout buildQuizLayer(Context c) {
        LinearLayout root = new LinearLayout(c);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setClipChildren(false);
        root.setClipToPadding(false);
        root.setPadding(dp(40), dp(20), dp(40), dp(18));

        // Clean Quiz Top Bar: Mascot, Q progress, tier badge, fruit progress, timer, Gear, Exit
        LinearLayout top = new LinearLayout(c);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(0, 0, 0, dp(10));

        quizMascot = new MascotView(c);
        top.addView(quizMascot, new LinearLayout.LayoutParams(dp(40), dp(40)));
        addSpacer(top, 8);

        quizHeaderInfo = makeText(16, 0xFFFAF7F0, true);
        top.addView(quizHeaderInfo);

        addSpacer(top, 10);
        quizPointsBadge = makeText(12, 0xFF0F172A, true);
        quizPointsBadge.setPadding(dp(10), dp(4), dp(10), dp(4));
        top.addView(quizPointsBadge);

        addSpacer(top, 10);
        quizFruitBadge = makeText(12, 0xFF34D399, true);
        quizFruitBadge.setPadding(dp(10), dp(4), dp(10), dp(4));
        GradientDrawable qfbg = new GradientDrawable();
        qfbg.setCornerRadius(dp(10));
        qfbg.setColor(0x2234D399);
        qfbg.setStroke(dp(1), 0x5534D399);
        quizFruitBadge.setBackground(qfbg);
        top.addView(quizFruitBadge);

        addSpacer(top, 10);
        quizTimerText = makeText(14, 0xFFFBBF24, true);
        top.addView(quizTimerText);

        View flex = new View(c);
        top.addView(flex, new LinearLayout.LayoutParams(0, 1, 1f));

        quizGearBtn = makePill("⚙️ Settings", v -> openSettings());
        top.addView(quizGearBtn);
        addSpacer(top, 8);
        quizExitBtn = makePill("✕ Exit", v -> showHome());
        top.addView(quizExitBtn);

        root.addView(top, new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        ScrollView scroll = new ScrollView(c);
        scroll.setVerticalScrollBarEnabled(false);

        LinearLayout card = new LinearLayout(c);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setClipChildren(false);
        card.setClipToPadding(false);
        card.setPadding(dp(26), dp(18), dp(26), dp(18));
        card.setElevation(dp(10));
        GradientDrawable cbg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{0xFFFFFDF8, 0xFFF7F2E7}
        );
        cbg.setCornerRadius(dp(20));
        cbg.setStroke(dp(2), 0xFFD6CEBF);
        card.setBackground(cbg);

        diagramView = new MathDiagramView(c);
        GradientDrawable diagBg = new GradientDrawable();
        diagBg.setColor(0xFF132621);
        diagBg.setCornerRadius(dp(12));
        diagBg.setStroke(dp(1), 0xFF284B42);
        diagramView.setBackground(diagBg);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dp(440), dp(152));
        dlp.gravity = Gravity.CENTER_HORIZONTAL;
        dlp.bottomMargin = dp(10);
        card.addView(diagramView, dlp);

        promptView = makeText(18, 0xFF1E293B, true);
        promptView.setTypeface(Typeface.create("serif", Typeface.BOLD));
        promptView.setSingleLine(false);
        promptView.setMaxLines(4);
        promptView.setPadding(0, 0, 0, dp(10));
        card.addView(promptView);

        // Action Row: Read, Hint 1/2 (Practice), Skip & Review/Submit (Exam)
        LinearLayout hintRow = new LinearLayout(c);
        hintRow.setOrientation(LinearLayout.HORIZONTAL);
        hintRow.setPadding(0, 0, 0, dp(8));

        readAgainBtn = makePill("🔊 Read", v -> {
            if (qIdx < sessionQs.size()) speak(sessionQs.get(qIdx).prompt);
        });
        LinearLayout.LayoutParams rblp = new LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        rblp.rightMargin = dp(10);
        hintRow.addView(readAgainBtn, rblp);

        hint1Btn = makePill("💬 Ask Draco", v -> showHint(1));
        LinearLayout.LayoutParams h1lp = new LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        h1lp.rightMargin = dp(10);
        hintRow.addView(hint1Btn, h1lp);

        hint2Btn = makePill("🔍 Draco's Map", v -> showHint(2));
        hintRow.addView(hint2Btn);

        skipBtn = makePill("⏭ Skip", v -> skipCurrentQuestion());
        LinearLayout.LayoutParams sklp = new LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        sklp.rightMargin = dp(10);
        hintRow.addView(skipBtn, sklp);

        submitExamBtn = makePrimaryPill("✓ Review & Submit", v -> trySubmitExam());
        hintRow.addView(submitExamBtn);

        card.addView(hintRow);

        hintBox = makeText(14, 0xFF78350F, true);
        hintBox.setPadding(dp(14), dp(10), dp(14), dp(10));
        hintBox.setSingleLine(false);
        GradientDrawable hbg = new GradientDrawable();
        hbg.setCornerRadius(dp(10));
        hbg.setColor(0xFFFEF3C7);
        hbg.setStroke(dp(1), 0xFFF59E0B);
        hintBox.setBackground(hbg);
        LinearLayout.LayoutParams hblp = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        hblp.bottomMargin = dp(10);
        card.addView(hintBox, hblp);

        // Responsive Choice Rows (1 row of 5 when compact, 2 rows when longer)
        String[] letters = {"A", "B", "C", "D", "E"};
        choiceRow1 = new LinearLayout(c);
        choiceRow1.setOrientation(LinearLayout.HORIZONTAL);
        choiceRow1.setClipChildren(false);
        choiceRow1.setClipToPadding(false);
        LinearLayout.LayoutParams r1lp = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        r1lp.bottomMargin = dp(8);

        choiceRow2 = new LinearLayout(c);
        choiceRow2.setOrientation(LinearLayout.HORIZONTAL);
        choiceRow2.setClipChildren(false);
        choiceRow2.setClipToPadding(false);

        for (int i = 0; i < 5; i++) {
            final int idx = i;
            TextView cb = makeText(15, 0xFF1E293B, true);
            cb.setSingleLine(false);
            cb.setMaxLines(2);
            cb.setEllipsize(TextUtils.TruncateAt.END);
            cb.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
            cb.setPadding(dp(12), dp(10), dp(12), dp(10));
            cb.setMinHeight(dp(54));
            cb.setFocusable(true);
            cb.setFocusableInTouchMode(true);
            cb.setClickable(true);
            cb.setTag(letters[i]);
            styleChoice(cb, 0, false);
            cb.setOnFocusChangeListener((v, hasFocus) -> {
                if (!answeredCurrent) {
                    boolean picked = isExamMode && qIdx < examAnswers.length && examAnswers[qIdx] == idx;
                    styleChoice(cb, picked ? 3 : 0, hasFocus);
                    animateFocus(cb, hasFocus);
                }
            });
            cb.setOnClickListener(v -> onChoiceSelected(idx));
            choiceBtns[i] = cb;
        }
        card.addView(choiceRow1, r1lp);
        card.addView(choiceRow2, new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        // Step-by-Step + Visual Explanation Card
        explainCard = new LinearLayout(c);
        explainCard.setOrientation(LinearLayout.VERTICAL);
        explainCard.setPadding(dp(16), dp(12), dp(16), dp(12));
        GradientDrawable ebg = new GradientDrawable();
        ebg.setCornerRadius(dp(12));
        ebg.setColor(0xFFEEF6F3);
        ebg.setStroke(dp(1), 0xFF0D9488);
        explainCard.setBackground(ebg);
        LinearLayout.LayoutParams eclp = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        eclp.topMargin = dp(12);

        explainTitle = makeText(15, 0xFF065F46, true);
        explainCard.addView(explainTitle);

        explainDiagramView = new MathDiagramView(c);
        GradientDrawable edbg = new GradientDrawable();
        edbg.setColor(0xFF132621);
        edbg.setCornerRadius(dp(10));
        edbg.setStroke(dp(1), 0xFF284B42);
        explainDiagramView.setBackground(edbg);
        LinearLayout.LayoutParams edlp = new LinearLayout.LayoutParams(dp(440), dp(112));
        edlp.gravity = Gravity.CENTER_HORIZONTAL;
        edlp.topMargin = dp(8);
        edlp.bottomMargin = dp(6);
        explainCard.addView(explainDiagramView, edlp);

        explainBody = makeText(14, 0xFF1E293B, false);
        explainBody.setSingleLine(false);
        explainBody.setPadding(0, dp(4), 0, dp(10));
        explainCard.addView(explainBody);

        nextBtn = makePrimaryPill("Next ➔", v -> advanceQuestion());
        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        nlp.gravity = Gravity.END;
        explainCard.addView(nextBtn, nlp);

        card.addView(explainCard, eclp);

        scroll.addView(card);
        root.addView(scroll, new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f));
        return root;
    }

    // -------------------------------------------------------------------------
    // RESULT LAYER
    // -------------------------------------------------------------------------
    private LinearLayout buildResultLayer(Context c) {
        LinearLayout root = new LinearLayout(c);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setClipChildren(false);
        root.setClipToPadding(false);
        root.setPadding(dp(48), dp(32), dp(48), dp(32));

        LinearLayout card = new LinearLayout(c);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setClipChildren(false);
        card.setClipToPadding(false);
        card.setPadding(dp(34), dp(22), dp(34), dp(22));
        card.setElevation(dp(12));
        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{0xEE183C33, 0xEE112822}
        );
        bg.setCornerRadius(dp(22));
        bg.setStroke(dp(2), 0x88F59E0B);
        card.setBackground(bg);

        LinearLayout heroRow = new LinearLayout(c);
        heroRow.setOrientation(LinearLayout.HORIZONTAL);
        heroRow.setGravity(Gravity.CENTER);
        resMascot = new MascotView(c);
        heroRow.addView(resMascot, new LinearLayout.LayoutParams(dp(92), dp(92)));
        addSpacer(heroRow, 16);
        resFruitTree = new FruitTreeView(c);
        heroRow.addView(resFruitTree, new LinearLayout.LayoutParams(dp(140), dp(124)));
        card.addView(heroRow);

        resTitle = makeText(24, 0xFFFAF7F0, true);
        resTitle.setTypeface(Typeface.create("serif", Typeface.BOLD));
        card.addView(resTitle);

        resScore = makeText(32, 0xFFFBBF24, true);
        resScore.setPadding(0, dp(10), 0, dp(6));
        card.addView(resScore);

        resFruitBanner = makeText(14, 0xFF34D399, true);
        resFruitBanner.setGravity(Gravity.CENTER);
        resFruitBanner.setSingleLine(false);
        resFruitBanner.setPadding(dp(14), dp(8), dp(14), dp(8));
        GradientDrawable fbg = new GradientDrawable();
        fbg.setCornerRadius(dp(10));
        fbg.setColor(0x2234D399);
        fbg.setStroke(dp(1), 0x6634D399);
        resFruitBanner.setBackground(fbg);
        LinearLayout.LayoutParams fblp = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        fblp.bottomMargin = dp(10);
        card.addView(resFruitBanner, fblp);

        resBreakdown = makeText(14, 0xFFCBD5E1, false);
        resBreakdown.setGravity(Gravity.CENTER);
        resBreakdown.setSingleLine(false);
        resBreakdown.setPadding(0, 0, 0, dp(18));
        card.addView(resBreakdown);

        LinearLayout btnRow = new LinearLayout(c);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        btnRow.setGravity(Gravity.CENTER);

        resReviewBtn = makePrimaryPill("Retry Missed", v -> startReviewMissed());
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        rlp.rightMargin = dp(12);
        btnRow.addView(resReviewBtn, rlp);

        resAgainBtn = makePill("Try Again", v -> {
            if (isExamMode) startExam(currentExamIdx);
            else startPractice(currentTopic);
        });
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        alp.rightMargin = dp(12);
        btnRow.addView(resAgainBtn, alp);

        resHomeBtn = makePill("Home", v -> showHome());
        btnRow.addView(resHomeBtn);

        card.addView(btnRow);
        root.addView(card, new LinearLayout.LayoutParams(dp(660), LayoutParams.WRAP_CONTENT));
        return root;
    }

    // -------------------------------------------------------------------------
    // GEAR SETTINGS MODAL
    // -------------------------------------------------------------------------
    private FrameLayout buildSettingsOverlay(Context c) {
        FrameLayout scrim = new FrameLayout(c);
        scrim.setBackgroundColor(0xBB07110E);
        scrim.setVisibility(View.GONE);
        scrim.setClickable(true);

        LinearLayout panel = new LinearLayout(c);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(28), dp(22), dp(28), dp(22));
        GradientDrawable pbg = new GradientDrawable();
        pbg.setColor(0xFF15322A);
        pbg.setCornerRadius(dp(18));
        pbg.setStroke(dp(2), 0x88FBBF24);
        panel.setBackground(pbg);

        TextView title = makeText(20, 0xFFFAF7F0, true);
        title.setTypeface(Typeface.create("serif", Typeface.BOLD));
        title.setText("⚙️ Settings (" + GradeConfig.getActive().label + ")");
        title.setPadding(0, 0, 0, dp(14));
        panel.addView(title);

        setTtsBtn = makePill("", v -> toggleTts());
        addSettingRow(panel, "Voice Read-Aloud", setTtsBtn);

        setSfxBtn = makePill("", v -> toggleSfx());
        addSettingRow(panel, "Game Sound Chimes", setSfxBtn);

        setVoiceStyleBtn = makePill("", v -> cycleVoicePreset());
        addSettingRow(panel, "Voice Tone / Style", setVoiceStyleBtn);

        setExamTimeBtn = makePill("", v -> cycleExamDuration());
        addSettingRow(panel, "Mock Exam Timer", setExamTimeBtn);

        LinearLayout scaleRow = new LinearLayout(c);
        scaleRow.setOrientation(LinearLayout.HORIZONTAL);
        setDecBtn = makePill("A-", v -> adjustScale(-1));
        setIncBtn = makePill("A+", v -> adjustScale(1));
        scaleRow.addView(setDecBtn);
        addSpacer(scaleRow, 8);
        scaleRow.addView(setIncBtn);
        addSettingRow(panel, "Text Size", scaleRow);

        setConditionsBtn = makePill("", v -> toggleExamConditions());
        addSettingRow(panel, "Show Exam Conditions", setConditionsBtn);

        setMotionBtn = makePill("", v -> toggleReducedMotion());
        addSettingRow(panel, "Reduced Motion", setMotionBtn);

        LinearLayout bottomRow = new LinearLayout(c);
        bottomRow.setOrientation(LinearLayout.HORIZONTAL);
        bottomRow.setGravity(Gravity.END);
        bottomRow.setPadding(0, dp(12), 0, 0);

        setFruitBookBtn = makePill("🌳 My Fruit Book", v -> {
            closeSettings();
            openFruitBook();
        });
        LinearLayout.LayoutParams fblp = new LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        fblp.rightMargin = dp(10);
        bottomRow.addView(setFruitBookBtn, fblp);

        setCloseBtn = makePrimaryPill("Done", v -> closeSettings());
        bottomRow.addView(setCloseBtn);
        panel.addView(bottomRow);

        FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(dp(560), LayoutParams.WRAP_CONTENT);
        flp.gravity = Gravity.CENTER;
        scrim.addView(panel, flp);
        return scrim;
    }

    private void addSettingRow(LinearLayout parent, String label, View control) {
        LinearLayout row = new LinearLayout(getContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(5), 0, dp(5));

        TextView lbl = makeText(14, 0xFFE2E8F0, true);
        lbl.setText(label);
        row.addView(lbl, new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
        row.addView(control);
        parent.addView(row);
    }

    private void setBackgroundFocusBlocked(boolean block) {
        int mode = block ? ViewGroup.FOCUS_BLOCK_DESCENDANTS : ViewGroup.FOCUS_AFTER_DESCENDANTS;
        welcomeLayer.setDescendantFocusability(mode);
        homeLayer.setDescendantFocusability(mode);
        quizLayer.setDescendantFocusability(mode);
        resultLayer.setDescendantFocusability(mode);
    }

    private void openSettings() {
        setBackgroundFocusBlocked(true);
        refreshSettingsLabels();
        settingsOverlay.setVisibility(View.VISIBLE);
        setTtsBtn.post(setTtsBtn::requestFocus);
    }

    private void closeSettings() {
        settingsOverlay.setVisibility(View.GONE);
        setBackgroundFocusBlocked(false);
        if (uiState == STATE_HOME) {
            updateExamLabel();
            updateExamButtons();
            homeGearBtn.post(homeGearBtn::requestFocus);
        } else if (uiState == STATE_QUIZ) {
            quizGearBtn.post(quizGearBtn::requestFocus);
        }
    }

    private void refreshSettingsLabels() {
        boolean on = MathStore.isTtsEnabled(getContext());
        setTtsBtn.setText(on ? "🔊 Voice: ON" : "🔇 Voice: OFF");
        setSfxBtn.setText(MathStore.isSfxEnabled(getContext()) ? "🔔 Chimes: ON" : "🔕 Chimes: OFF");
        setVoiceStyleBtn.setText("🎙 " + MathStore.VOICE_LABELS[MathStore.getVoicePreset(getContext())] + " ▾");
        setExamTimeBtn.setText("⏱ " + MathStore.getExamDurationMin(getContext()) + " min ▾");
        setConditionsBtn.setText(MathStore.isShowExamConditions(getContext()) ? "👁 Shown" : "🙈 Hidden");
        setMotionBtn.setText(MathStore.isReducedMotion(getContext()) ? "🧘 ON" : "✨ OFF");
        updateScaleButtons();
    }

    // -------------------------------------------------------------------------
    // MY FRUIT BOOK & FRUIT TREE MODAL
    // -------------------------------------------------------------------------
    private FrameLayout buildFruitOverlay(Context c) {
        FrameLayout scrim = new FrameLayout(c);
        scrim.setBackgroundColor(0xCC07110E);
        scrim.setVisibility(View.GONE);
        scrim.setClickable(true);

        LinearLayout panel = new LinearLayout(c);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(26), dp(20), dp(26), dp(20));
        GradientDrawable pbg = new GradientDrawable();
        pbg.setColor(0xFF132A23);
        pbg.setCornerRadius(dp(18));
        pbg.setStroke(dp(2), 0x8834D399);
        panel.setBackground(pbg);

        LinearLayout hdr = new LinearLayout(c);
        hdr.setOrientation(LinearLayout.HORIZONTAL);
        hdr.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = makeText(20, 0xFFFAF7F0, true);
        title.setTypeface(Typeface.create("serif", Typeface.BOLD));
        title.setText("🌳 My Fruit Book (1 Fruit = 10 Solved Qs)");
        hdr.addView(title, new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));

        fruitStreakText = makeText(13, 0xFFFBBF24, true);
        hdr.addView(fruitStreakText);
        addSpacer(hdr, 12);
        fruitCloseBtn = makePrimaryPill("Close", v -> closeFruitBook());
        hdr.addView(fruitCloseBtn);
        panel.addView(hdr);

        fruitSummaryText = makeText(12, 0xFF94E2CD, true);
        fruitSummaryText.setPadding(0, dp(4), 0, 0);
        panel.addView(fruitSummaryText);

        LinearLayout body = new LinearLayout(c);
        body.setOrientation(LinearLayout.HORIZONTAL);
        body.setPadding(0, dp(12), 0, dp(8));

        fruitTreeView = new FruitTreeView(c);
        GradientDrawable tbg = new GradientDrawable();
        tbg.setColor(0xFF0C1D18);
        tbg.setCornerRadius(dp(14));
        tbg.setStroke(dp(1), 0x4434D399);
        fruitTreeView.setBackground(tbg);
        body.addView(fruitTreeView, new LinearLayout.LayoutParams(dp(270), dp(270)));

        addSpacer(body, 14);

        ScrollView gridScroll = new ScrollView(c);
        gridScroll.setVerticalScrollBarEnabled(false);
        fruitGridContainer = new LinearLayout(c);
        fruitGridContainer.setOrientation(LinearLayout.VERTICAL);
        gridScroll.addView(fruitGridContainer);
        body.addView(gridScroll, new LinearLayout.LayoutParams(0, dp(270), 1f));

        panel.addView(body);

        fruitDetailText = makeText(14, 0xFFFDE68A, false);
        fruitDetailText.setSingleLine(false);
        fruitDetailText.setPadding(dp(12), dp(8), dp(12), dp(8));
        GradientDrawable dbg = new GradientDrawable();
        dbg.setColor(0x22FBBF24);
        dbg.setCornerRadius(dp(10));
        dbg.setStroke(dp(1), 0x66FBBF24);
        fruitDetailText.setBackground(dbg);
        panel.addView(fruitDetailText);

        FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(dp(800), LayoutParams.WRAP_CONTENT);
        flp.gravity = Gravity.CENTER;
        scrim.addView(panel, flp);
        return scrim;
    }

    private void openFruitBook() {
        int totalSolved = MathStore.getTotalSolvedCount(getContext());
        int totalBank = MathBank.getAllQuestions().size();
        int unlocked = FruitCatalog.countUnlocked(totalSolved);
        int stage = MathStore.getDragonStage(totalSolved);
        int nextDragon = MathStore.getNextDragonThreshold(totalSolved);
        String dragonInfo = (stage >= 4) ? MathStore.DRAGON_STAGE_NAMES[stage] + " (Max!)"
                : MathStore.DRAGON_STAGE_NAMES[stage] + " (grows at " + nextDragon + " Qs)";
        fruitSummaryText.setText("Solved: " + totalSolved + " / " + totalBank + " Qs  ·  🐉 " + dragonInfo
                + "  ·  🌳 1 Fruit = 10 Qs (250 Qs completes Tree)");
        int streak = MathStore.getStreakDays(getContext());
        String streakBadge = streak >= 30 ? "🏆 " + streak + "-day Legendary Streak!"
                : (streak >= 7 ? "🌟 " + streak + "-day Rare Streak!"
                : (streak >= 3 ? "🔥 " + streak + "-day Streak!" : "📅 " + Math.max(1, streak) + "-day Streak"));
        if (MathStore.wasStreakRescued(getContext())) {
            streakBadge = "🐿️ Squirrel saved streak! (" + streak + "d)";
        }
        fruitStreakText.setText(streakBadge);
        fruitTreeView.bind(totalSolved, MathStore.getUnlockedDecorations(getContext()));

        fruitGridContainer.removeAllViews();
        Context c = getContext();
        for (int r = 0; r < 5; r++) {
            LinearLayout row = new LinearLayout(c);
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
            rlp.bottomMargin = dp(6);
            for (int col = 0; col < 5; col++) {
                final int idx = r * 5 + col;
                final FruitCatalog.Fruit f = FruitCatalog.FRUITS[idx];
                final boolean isUnlocked = idx < unlocked;
                TextView tile = makeText(12, isUnlocked ? Color.WHITE : 0xFF64748B, true);
                tile.setGravity(Gravity.CENTER);
                tile.setPadding(dp(6), dp(8), dp(6), dp(8));
                tile.setText(isUnlocked ? (f.emoji + "\n" + f.name) : ("🔒\n" + f.requiredSolved() + " Qs"));
                tile.setFocusable(true);
                tile.setFocusableInTouchMode(true);
                tile.setClickable(true);
                styleFruitTile(tile, isUnlocked, false, f.color);
                tile.setOnFocusChangeListener((v, hasFocus) -> {
                    styleFruitTile(tile, isUnlocked, hasFocus, f.color);
                    if (hasFocus) showFruitDetail(f, isUnlocked, totalSolved);
                });
                tile.setOnClickListener(v -> showFruitDetail(f, isUnlocked, totalSolved));
                LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, dp(52), 1f);
                if (col < 4) tlp.rightMargin = dp(6);
                row.addView(tile, tlp);
            }
            fruitGridContainer.addView(row, rlp);
        }

        if (unlocked > 0) {
            showFruitDetail(FruitCatalog.FRUITS[unlocked - 1], true, totalSolved);
        } else {
            int rem = FruitCatalog.remainingForNext(totalSolved);
            fruitDetailText.setText("Solve " + rem + " more practice questions to grow your first 🍎 Apple on the tree!");
        }
        setBackgroundFocusBlocked(true);
        fruitOverlay.setVisibility(View.VISIBLE);
        fruitCloseBtn.post(fruitCloseBtn::requestFocus);
    }

    private void showFruitDetail(FruitCatalog.Fruit f, boolean unlocked, int totalSolved) {
        if (unlocked) {
            fruitDetailText.setText(f.emoji + " " + f.name + " [" + f.rarity + "] — " + f.funFact);
        } else {
            int need = Math.max(0, f.requiredSolved() - totalSolved);
            fruitDetailText.setText("🔒 " + f.name + " (" + f.rarity + ") — Solve " + need + " more practice questions to unlock!");
        }
    }

    private void closeFruitBook() {
        fruitOverlay.setVisibility(View.GONE);
        setBackgroundFocusBlocked(false);
        if (uiState == STATE_HOME) fruitBadge.post(fruitBadge::requestFocus);
    }

    private void styleFruitTile(TextView tv, boolean unlocked, boolean focused, int accent) {
        GradientDrawable d = new GradientDrawable();
        d.setCornerRadius(dp(8));
        d.setColor(unlocked ? (focused ? 0xFF214A3F : 0xFF17362E) : 0xFF0E1D19);
        d.setStroke(dp(focused ? 2 : 1), focused ? 0xFFFBBF24 : (unlocked ? (accent & 0x88FFFFFF) : 0x33FFFFFF));
        tv.setBackground(d);
    }

    // -------------------------------------------------------------------------
    // PRE-SUBMIT EXAM SKIP REVIEW MODAL
    // -------------------------------------------------------------------------
    private FrameLayout buildExamReviewOverlay(Context c) {
        FrameLayout scrim = new FrameLayout(c);
        scrim.setBackgroundColor(0xCC07110E);
        scrim.setVisibility(View.GONE);
        scrim.setClickable(true);

        LinearLayout panel = new LinearLayout(c);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(28), dp(22), dp(28), dp(22));
        GradientDrawable pbg = new GradientDrawable();
        pbg.setColor(0xFF15322A);
        pbg.setCornerRadius(dp(18));
        pbg.setStroke(dp(2), 0xFFF59E0B);
        panel.setBackground(pbg);

        examReviewTitle = makeText(20, 0xFFFBBF24, true);
        panel.addView(examReviewTitle);

        examReviewMsg = makeText(14, 0xFFE2E8F0, false);
        examReviewMsg.setSingleLine(false);
        examReviewMsg.setPadding(0, dp(8), 0, dp(12));
        panel.addView(examReviewMsg);

        ScrollView sv = new ScrollView(c);
        sv.setVerticalScrollBarEnabled(false);
        examSkippedRow = new LinearLayout(c);
        examSkippedRow.setOrientation(LinearLayout.VERTICAL);
        sv.addView(examSkippedRow);
        panel.addView(sv, new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, dp(140)));

        LinearLayout btns = new LinearLayout(c);
        btns.setOrientation(LinearLayout.HORIZONTAL);
        btns.setClipChildren(false);
        btns.setClipToPadding(false);
        btns.setGravity(Gravity.END);
        btns.setPadding(0, dp(12), 0, 0);

        examBackBtn = makePrimaryPill("Back to Exam", v -> closeExamReviewOverlay());
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        blp.rightMargin = dp(10);
        btns.addView(examBackBtn, blp);

        examSubmitAnywayBtn = makePill("Submit Anyway", v -> {
            closeExamReviewOverlay();
            finalizeExamAndShowResult();
        });
        btns.addView(examSubmitAnywayBtn);
        panel.addView(btns);

        FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(dp(620), LayoutParams.WRAP_CONTENT);
        flp.gravity = Gravity.CENTER;
        scrim.addView(panel, flp);
        return scrim;
    }

    private void closeExamReviewOverlay() {
        examReviewOverlay.setVisibility(View.GONE);
        setBackgroundFocusBlocked(false);
    }

    // -------------------------------------------------------------------------
    // ASTY LABS ATTRIBUTION BADGE & ABOUT MODAL
    // -------------------------------------------------------------------------
    private LinearLayout buildAstyBadgeButton(Context c, OnClickListener onClick) {
        LinearLayout pill = new LinearLayout(c);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        pill.setPadding(dp(10), dp(5), dp(12), dp(5));
        pill.setElevation(dp(4));
        pill.setFocusable(true);
        pill.setFocusableInTouchMode(true);
        pill.setClickable(true);

        AstyLogoView logo = new AstyLogoView(c);
        pill.addView(logo, new LinearLayout.LayoutParams(dp(20), dp(20)));
        addSpacer(pill, 6);

        TextView lbl = makeText(12, 0xFFFAF7F0, true);
        lbl.setText("Asty Labs");
        pill.addView(lbl);

        styleAstyPill(pill, false);
        pill.setOnFocusChangeListener((v, hasFocus) -> {
            styleAstyPill(pill, hasFocus);
            animateFocus(pill, hasFocus);
        });
        pill.setOnClickListener(onClick);
        return pill;
    }

    private void styleAstyPill(LinearLayout pill, boolean focused) {
        GradientDrawable d = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                focused ? new int[]{0xFF2D6657, 0xFF1F4B3F} : new int[]{0xFF1A3D34, 0xFF132D26}
        );
        d.setCornerRadius(dp(12));
        d.setStroke(dp(focused ? 2 : 1), focused ? 0xFFFBBF24 : 0x66FBBF24);
        pill.setBackground(d);
    }

    private FrameLayout buildAboutOverlay(Context c) {
        FrameLayout scrim = new FrameLayout(c);
        scrim.setBackgroundColor(0xCC07110E);
        scrim.setVisibility(View.GONE);
        scrim.setClickable(true);

        LinearLayout panel = new LinearLayout(c);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER_HORIZONTAL);
        panel.setPadding(dp(34), dp(26), dp(34), dp(26));
        GradientDrawable pbg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF17382F, 0xFF0E231D}
        );
        pbg.setCornerRadius(dp(22));
        pbg.setStroke(dp(2), 0xFFFBBF24);
        panel.setBackground(pbg);

        AstyLogoView logo = new AstyLogoView(c);
        panel.addView(logo, new LinearLayout.LayoutParams(dp(64), dp(64)));

        TextView appTitle = makeText(22, 0xFFFAF7F0, true);
        appTitle.setTypeface(Typeface.create("serif", Typeface.BOLD));
        appTitle.setText("Math Genius · v1.0");
        appTitle.setPadding(0, dp(10), 0, dp(4));
        panel.addView(appTitle);

        TextView maker = makeText(15, 0xFFFBBF24, true);
        maker.setText("by Asty Labs  ·  astylabs.com");
        maker.setPadding(0, 0, 0, dp(12));
        panel.addView(maker);

        TextView suite = makeText(13, 0xFFD1FAE5, false);
        suite.setGravity(Gravity.CENTER);
        suite.setSingleLine(false);
        suite.setText("Asty Labs TV Family Suite\nMath Genius  ·  GeoGenius  ·  Parental Control\n\n100% Offline  ·  Zero Ads  ·  Zero Tracking");
        suite.setPadding(dp(16), dp(12), dp(16), dp(12));
        GradientDrawable sbg = new GradientDrawable();
        sbg.setColor(0x22FFFFFF);
        sbg.setCornerRadius(dp(12));
        sbg.setStroke(dp(1), 0x33FFFFFF);
        suite.setBackground(sbg);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        slp.bottomMargin = dp(18);
        panel.addView(suite, slp);

        aboutCloseBtn = makePrimaryPill("Close", v -> closeAbout());
        panel.addView(aboutCloseBtn);

        FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(dp(520), LayoutParams.WRAP_CONTENT);
        flp.gravity = Gravity.CENTER;
        scrim.addView(panel, flp);
        return scrim;
    }

    private void openAbout() {
        setBackgroundFocusBlocked(true);
        aboutOverlay.setVisibility(View.VISIBLE);
        aboutCloseBtn.post(aboutCloseBtn::requestFocus);
    }

    private void closeAbout() {
        aboutOverlay.setVisibility(View.GONE);
        setBackgroundFocusBlocked(false);
        if (uiState == STATE_HOME) homeAstyBtn.post(homeAstyBtn::requestFocus);
    }

    // -------------------------------------------------------------------------
    // MYSTERY BOX OVERLAY
    // -------------------------------------------------------------------------
    private FrameLayout buildMysteryOverlay(Context c) {
        FrameLayout scrim = new FrameLayout(c);
        scrim.setBackgroundColor(0xCC07110E);
        scrim.setVisibility(View.GONE);
        scrim.setClickable(true);

        LinearLayout panel = new LinearLayout(c);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER_HORIZONTAL);
        panel.setPadding(dp(34), dp(26), dp(34), dp(26));
        GradientDrawable pbg = new GradientDrawable();
        pbg.setColor(0xFF15322A);
        pbg.setCornerRadius(dp(22));
        pbg.setStroke(dp(2), 0xFFFBBF24);
        panel.setBackground(pbg);

        mysteryEmoji = makeText(48, Color.WHITE, true);
        mysteryEmoji.setPadding(0, 0, 0, dp(8));
        panel.addView(mysteryEmoji);

        mysteryTitle = makeText(22, 0xFFFBBF24, true);
        mysteryTitle.setTypeface(Typeface.create("serif", Typeface.BOLD));
        panel.addView(mysteryTitle);

        mysteryDesc = makeText(15, 0xFFE2E8F0, false);
        mysteryDesc.setGravity(Gravity.CENTER);
        mysteryDesc.setSingleLine(false);
        mysteryDesc.setPadding(0, dp(8), 0, dp(18));
        panel.addView(mysteryDesc);

        mysteryActionBtn = makePrimaryPill("✨ Open Mystery Box!", v -> onMysteryBoxClick());
        panel.addView(mysteryActionBtn);

        FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(dp(520), LayoutParams.WRAP_CONTENT);
        flp.gravity = Gravity.CENTER;
        scrim.addView(panel, flp);
        return scrim;
    }

    private void showMysteryBoxPrompt() {
        mysteryOpened = false;
        mysteryEmoji.setText("🎁");
        mysteryEmoji.setScaleX(1f);
        mysteryEmoji.setScaleY(1f);
        mysteryTitle.setText("Mystery Box Ready!");
        mysteryDesc.setText("Draco found a surprise chest for your hard work!");
        mysteryActionBtn.setText("✨ Open Box!");
        setBackgroundFocusBlocked(true);
        mysteryOverlay.setVisibility(View.VISIBLE);
        android.animation.ObjectAnimator wobble = android.animation.ObjectAnimator.ofFloat(
                mysteryEmoji, "rotation", -10f, 10f);
        wobble.setDuration(260L);
        wobble.setRepeatCount(4);
        wobble.setRepeatMode(android.animation.ValueAnimator.REVERSE);
        wobble.start();
        mysteryActionBtn.post(mysteryActionBtn::requestFocus);
    }

    private void onMysteryBoxClick() {
        if (!mysteryOpened) {
            mysteryOpened = true;
            mysteryEmoji.setRotation(0f);
            mysteryEmoji.setScaleX(0.35f);
            mysteryEmoji.setScaleY(0.35f);
            mysteryEmoji.animate().scaleX(1.2f).scaleY(1.2f).setDuration(240L)
                    .setInterpolator(new android.view.animation.OvershootInterpolator(2f))
                    .withEndAction(() -> mysteryEmoji.animate().scaleX(1f).scaleY(1f).setDuration(140L).start())
                    .start();
            particleView.burst(ParticleView.MODE_CELEBRATE, getWidth() * 0.5f, getHeight() * 0.42f);
            SoundFx.playUnlock(MathStore.isSfxEnabled(getContext()));

            int deco = MathStore.unlockNextDecorationOrCoins(getContext(), rng);
            if (deco >= 0) {
                mysteryEmoji.setText(MathStore.DECORATION_EMOJIS[deco]);
                mysteryTitle.setText("Unlocked: " + MathStore.DECORATION_NAMES[deco] + "!");
                mysteryDesc.setText("Added to your Fruit Tree in My Fruit Book!");
            } else {
                mysteryEmoji.setText("🪙");
                mysteryTitle.setText("+25 Bonus Coins!");
                mysteryDesc.setText("Your Fruit Tree has all 6 decorations! Bonus coins added.");
            }
            mysteryActionBtn.setText("Awesome!");
            if (MathStore.isTtsEnabled(getContext())) speak(mysteryTitle.getText().toString());
        } else {
            mysteryOverlay.setVisibility(View.GONE);
            setBackgroundFocusBlocked(false);
            resHomeBtn.post(resHomeBtn::requestFocus);
        }
    }

    // -------------------------------------------------------------------------
    // NAVIGATION & GAME FLOW
    // -------------------------------------------------------------------------
    private void showWelcome() {
        uiState = STATE_WELCOME;
        handler.removeCallbacks(timerTick);
        stopSpeaking();

        setBackgroundFocusBlocked(false);
        boolean reduced = MathStore.isReducedMotion(getContext());
        notebookBackdrop.setVisibility(View.VISIBLE);
        notebookBackdrop.setAnimating(!reduced);
        transitionIn(welcomeLayer);
        homeLayer.setVisibility(View.GONE);
        quizLayer.setVisibility(View.GONE);
        resultLayer.setVisibility(View.GONE);
        settingsOverlay.setVisibility(View.GONE);
        fruitOverlay.setVisibility(View.GONE);
        examReviewOverlay.setVisibility(View.GONE);
        mysteryOverlay.setVisibility(View.GONE);
        aboutOverlay.setVisibility(View.GONE);

        int totalSolved = MathStore.getTotalSolvedCount(getContext());
        int stage = MathStore.getDragonStage(totalSolved);
        int nextTarget = MathStore.getNextDragonThreshold(totalSolved);
        welcomeMascot.bind(totalSolved);
        welcomeMascot.setAnimating(!reduced);

        welcomeTitle.setText("🐉 Draco wants help!");
        String growthMsg = (stage >= 4)
                ? "Stage: " + MathStore.DRAGON_STAGE_NAMES[stage] + " (Max!)"
                : "Stage: " + MathStore.DRAGON_STAGE_NAMES[stage] + " · Grows at " + nextTarget + " Qs (" + totalSolved + " solved)";
        welcomeStageText.setText(growthMsg);

        int mask = MathStore.getDailyQuestMask(getContext());
        int geoLogicDone = (((mask & (1 << 3)) != 0) ? 1 : 0) + (((mask & (1 << 4)) != 0) ? 1 : 0);
        String q1 = ((mask & 1) != 0 ? "✅" : "□") + " Solve Pattern Puzzles";
        String q2 = ((mask & 2) != 0 ? "✅" : "□") + " Explore Geometry & Logic" + ((mask & 2) == 0 && geoLogicDone == 1 ? " (1/2)" : "");
        String q3 = ((mask & 4) != 0 ? "✅" : "□") + " Finish Today's 5-Q Dragon Quest";
        welcomeQuestList.setText("TODAY'S QUEST (" + MathStore.countDailyQuestsDone(getContext()) + "/3)\n" + q1 + "\n" + q2 + "\n" + q3);

        welcomeStartBtn.post(welcomeStartBtn::requestFocus);
    }

    private void showHome() {
        uiState = STATE_HOME;
        handler.removeCallbacks(timerTick);
        stopSpeaking();

        setBackgroundFocusBlocked(false);
        notebookBackdrop.setVisibility(View.VISIBLE);
        notebookBackdrop.setAnimating(!MathStore.isReducedMotion(getContext()));
        welcomeMascot.setAnimating(false);
        welcomeLayer.setVisibility(View.GONE);
        transitionIn(homeLayer);
        quizLayer.setVisibility(View.GONE);
        resultLayer.setVisibility(View.GONE);
        settingsOverlay.setVisibility(View.GONE);
        fruitOverlay.setVisibility(View.GONE);
        examReviewOverlay.setVisibility(View.GONE);
        mysteryOverlay.setVisibility(View.GONE);
        aboutOverlay.setVisibility(View.GONE);

        int totalSolved = MathStore.getTotalSolvedCount(getContext());
        int fruits = FruitCatalog.countUnlocked(totalSolved);
        int stage = MathStore.getDragonStage(totalSolved);
        homeDragonBtn.setText("🐉 " + MathStore.DRAGON_STAGE_NAMES[stage]);
        fruitBadge.setText("🌳 " + fruits + "/" + FruitCatalog.MAX_FRUITS + " Fruits");
        homeQuestBtn.setText("🌟 Quest " + MathStore.countDailyQuestsDone(getContext()) + "/3");
        updateExamLabel();
        lockNoticeBanner.setVisibility(View.GONE);

        float textScale = MathStore.getTextScale(getContext());
        for (int t = 0; t < 6; t++) {
            List<MathQuestion> pool = MathBank.getTopicQuestions(t);
            int solved = MathStore.countSolvedInPool(getContext(), pool);
            worldCards[t].bind(solved, pool.size(), textScale);
        }

        updateExamButtons();
        if (SessionManager.hasSavedExam(getContext())) {
            resumeExamBtn.setText(SessionManager.getSavedExamSummary(getContext()));
            resumeRow.setVisibility(View.VISIBLE);
        } else {
            resumeRow.setVisibility(View.GONE);
        }

        worldCards[0].post(worldCards[0]::requestFocus);
    }

    private void updateExamButtons() {
        boolean showCond = MathStore.isShowExamConditions(getContext());
        int lowestSolved = MathStore.getLowestSectionSolved(getContext());
        for (int e = 0; e < 4; e++) {
            boolean unlocked = MathStore.isExamUnlocked(getContext(), e);
            int req = MathStore.getExamRequiredSolved(e);
            if (!unlocked) {
                examBtns[e].setText(showCond
                        ? ("🔒 Exam " + (e + 1) + "\nNeed " + req + "/sec (" + lowestSolved + ")")
                        : ("🔒 Exam " + (e + 1)));
                examBtns[e].setAlpha(0.65f);
            } else {
                int best = MathStore.getBestExamScore(getContext(), e);
                examBtns[e].setText(showCond
                        ? ("Exam " + (e + 1) + "\n" + (best >= 0 ? best + "/96 pts" : "24 Qs"))
                        : ("Exam " + (e + 1) + (best >= 0 ? " · " + best + "/96" : "")));
                examBtns[e].setAlpha(1.0f);
            }
        }
        int bestSprint = MathStore.getBestExamScore(getContext(), 4);
        examBtns[4].setText(showCond
                ? ("⚡ Quick 15m\n" + (bestSprint >= 0 ? bestSprint + " pts" : "10 Qs"))
                : "⚡ Quick 15m");
        examBtns[4].setAlpha(1.0f);
    }

    private void updateExamLabel() {
        if (MathStore.isShowExamConditions(getContext())) {
            examLbl.setText("MOCK EXAMS (24 Qs · 96 PTS MAX · GRADE 2: NO NEGATIVE MARKING) & QUICK SPRINT");
        } else {
            examLbl.setText("MOCK EXAMS & QUICK SPRINT");
        }
    }

    private void startPractice(int topic) {
        isExamMode = false;
        isReviewMode = false;
        isDailyAdventure = false;
        currentTopic = topic;
        sessionQs = MathBank.buildPracticeSet(topic, MathStore.getSeenIds(getContext()), 10, rng);
        beginSession();
    }

    private void startDailyAdventure() {
        isExamMode = false;
        isReviewMode = false;
        isDailyAdventure = true;
        currentTopic = MathStore.TOPIC_PATTERNS;
        List<MathQuestion> picked = new ArrayList<>(5);
        int[] topics = {MathStore.TOPIC_PATTERNS, MathStore.TOPIC_GEOMETRY, MathStore.TOPIC_NUMBERS,
                MathStore.TOPIC_LOGIC, MathStore.TOPIC_MEASURE};
        java.util.Set<String> seen = MathStore.getSeenIds(getContext());
        for (int t : topics) {
            List<MathQuestion> one = MathBank.buildPracticeSet(t, seen, 1, rng);
            if (!one.isEmpty()) picked.add(one.get(0));
        }
        sessionQs = picked;
        beginSession();
    }

    private void startExam(int examIdx) {
        if (examIdx < 4 && !MathStore.isExamUnlocked(getContext(), examIdx)) {
            int req = MathStore.getExamRequiredSolved(examIdx);
            int lowest = MathStore.getLowestSectionSolved(getContext());
            String msg = "🔒 Solve at least " + req + " questions in all 6 sections to unlock Exam "
                    + (examIdx + 1) + " (lowest section: " + lowest + "/" + req + ")";
            lockNoticeBanner.setText(msg);
            lockNoticeBanner.setVisibility(View.VISIBLE);
            if (MathStore.isTtsEnabled(getContext())) speak(msg);
            return;
        }
        isExamMode = true;
        isReviewMode = false;
        currentExamIdx = examIdx;
        if (examIdx == 4) {
            int nonExamPool = MathBank.getAllQuestions().size() - MathBank.getMockExamQuestionIds().size();
            sessionQs = MathBank.buildQuickSprint(MathStore.getSprintSeenIds(getContext()), rng);
            MathStore.recordSprintSeen(getContext(), sessionQs, nonExamPool);
            remainingSec = 15 * 60;
        } else {
            sessionQs = MathBank.buildMockExam(examIdx);
            remainingSec = MathStore.getExamDurationMin(getContext()) * 60;
        }
        beginSession();
        SessionManager.saveExam(getContext(), examIdx, qIdx, remainingSec, sessionQs, examAnswers);
        handler.removeCallbacks(timerTick);
        handler.postDelayed(timerTick, 1000L);
    }

    private void resumeSavedExam() {
        SessionManager.SavedExam saved = SessionManager.loadSavedExam(getContext());
        if (saved == null) {
            resumeRow.setVisibility(View.GONE);
            return;
        }
        isExamMode = true;
        isReviewMode = false;
        isDailyAdventure = false;
        currentExamIdx = saved.examIdx;
        sessionQs = saved.questions;
        remainingSec = saved.remainingSec;
        beginSession();
        qIdx = saved.qIdx;
        examAnswers = saved.answers;
        renderQuestion();
        handler.removeCallbacks(timerTick);
        handler.postDelayed(timerTick, 1000L);
    }

    private void startReviewMissed() {
        if (missedQs.isEmpty()) return;
        isExamMode = false;
        isReviewMode = true;
        sessionQs = new ArrayList<>(missedQs);
        beginSession();
    }

    private void beginSession() {
        uiState = STATE_QUIZ;
        qIdx = 0;
        earnedPoints = 0;
        maxPoints = 0;
        c3Hit = c4Hit = c5Hit = 0;
        c3Tot = c4Tot = c5Tot = 0;
        sessionStartSolved = MathStore.getTotalSolvedCount(getContext());
        if (!isReviewMode) missedQs.clear();

        examAnswers = new int[sessionQs.size()];
        Arrays.fill(examAnswers, -1);

        for (MathQuestion q : sessionQs) {
            maxPoints += q.points;
            if (q.points == 3) c3Tot++;
            else if (q.points == 4) c4Tot++;
            else c5Tot++;
        }

        notebookBackdrop.setAnimating(false);
        notebookBackdrop.setVisibility(View.GONE);
        welcomeMascot.setAnimating(false);
        welcomeLayer.setVisibility(View.GONE);
        homeLayer.setVisibility(View.GONE);
        transitionIn(quizLayer);
        resultLayer.setVisibility(View.GONE);
        renderQuestion();
    }

    private void renderQuestion() {
        MathQuestion q = sessionQs.get(qIdx);
        answeredCurrent = false;

        String prefix = isReviewMode ? "Retry Missed · "
                : (isDailyAdventure ? "🐉 Daily Adventure · "
                : (isExamMode ? (currentExamIdx == 4 ? "Quick Sprint · " : "Exam " + (currentExamIdx + 1) + " · ")
                : MathStore.TOPIC_ICONS[currentTopic] + " "));
        quizHeaderInfo.setText(prefix + "Q " + (qIdx + 1) + " / " + sessionQs.size());
        int totalSolved = MathStore.getTotalSolvedCount(getContext());
        boolean reduced = MathStore.isReducedMotion(getContext());
        quizMascot.bind(totalSolved);
        quizMascot.setAnimating(!reduced);
        quizMascot.setMood(MascotView.MOOD_IDLE);
        quizFruitBadge.setText("🌳 " + FruitCatalog.countUnlocked(totalSolved) + "/25");
        float scale = MathStore.getTextScale(getContext());
        diagramView.setTextScale(scale);
        explainDiagramView.setTextScale(scale);

        if (isExamMode) {
            quizPointsBadge.setText(q.points + " pts");
        } else {
            quizPointsBadge.setText(q.points == 3 ? "🟢 Explorer" : (q.points == 4 ? "🟡 Adventure" : "🟠 Master Quest"));
        }
        GradientDrawable pbg = new GradientDrawable();
        pbg.setCornerRadius(dp(10));
        pbg.setColor(q.points == 3 ? 0xFF34D399 : (q.points == 4 ? 0xFF38BDF8 : 0xFFF59E0B));
        quizPointsBadge.setBackground(pbg);

        quizTimerText.setVisibility(isExamMode ? View.VISIBLE : View.GONE);
        if (isExamMode) updateTimerLabel();

        if (q.visualType == MathQuestion.VIS_NONE) {
            diagramView.setVisibility(View.GONE);
        } else {
            diagramView.setVisibility(View.VISIBLE);
            diagramView.bind(q.visualType, q.vArgs, false);
        }

        promptView.setText(q.prompt);

        boolean allowHints = !isExamMode;
        hint1Btn.setVisibility(allowHints ? View.VISIBLE : View.GONE);
        hint2Btn.setVisibility(allowHints ? View.VISIBLE : View.GONE);
        skipBtn.setVisibility(isExamMode ? View.VISIBLE : View.GONE);
        submitExamBtn.setVisibility(isExamMode ? View.VISIBLE : View.GONE);
        hintBox.setVisibility(View.GONE);
        explainCard.setVisibility(View.GONE);

        // Responsive 5-choice layout: 1 row of 5 if concise, 2 rows (3+2) otherwise
        int maxLen = 0;
        for (String ch : q.choices) {
            if (ch != null && ch.length() > maxLen) maxLen = ch.length();
        }
        boolean singleRow = maxLen <= 14 && MathStore.getTextScale(getContext()) <= 1.05f;
        layoutChoiceRows(singleRow);

        String[] letters = {"A", "B", "C", "D", "E"};
        for (int i = 0; i < 5; i++) {
            choiceBtns[i].setText(letters[i] + ") " + q.choices[i]);
            choiceBtns[i].setFocusable(true);
            boolean picked = isExamMode && qIdx < examAnswers.length && examAnswers[qIdx] == i;
            styleChoice(choiceBtns[i], picked ? 3 : 0, i == 0);
        }
        choiceBtns[0].post(choiceBtns[0]::requestFocus);

        if (MathStore.isTtsEnabled(getContext())) {
            speak(q.prompt);
        }
    }

    private void layoutChoiceRows(boolean singleRow) {
        choiceRow1.removeAllViews();
        choiceRow2.removeAllViews();
        if (singleRow) {
            choiceRow2.setVisibility(View.GONE);
            for (int i = 0; i < 5; i++) {
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
                if (i < 4) clp.rightMargin = dp(8);
                choiceRow1.addView(choiceBtns[i], clp);
            }
        } else {
            choiceRow2.setVisibility(View.VISIBLE);
            for (int i = 0; i < 5; i++) {
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
                if (i < 3) {
                    if (i < 2) clp.rightMargin = dp(10);
                    choiceRow1.addView(choiceBtns[i], clp);
                } else {
                    if (i == 3) clp.rightMargin = dp(10);
                    choiceRow2.addView(choiceBtns[i], clp);
                }
            }
        }
    }

    private void showHint(int level) {
        MathQuestion q = sessionQs.get(qIdx);
        String text = (level == 1) ? ("🐉 Draco's Hint: " + q.hint1) : ("🔍 Draco's Visual Guide: " + q.hint2);
        hintBox.setText(text);
        hintBox.setVisibility(View.VISIBLE);
        if (level == 2) {
            diagramView.setVisualHint(true);
        }
        if (MathStore.isTtsEnabled(getContext())) {
            speak(level == 1 ? q.hint1 : q.hint2);
        }
    }

    private void skipCurrentQuestion() {
        if (!isExamMode) return;
        SessionManager.saveExam(getContext(), currentExamIdx, Math.min(qIdx + 1, sessionQs.size() - 1),
                remainingSec, sessionQs, examAnswers);
        if (qIdx + 1 < sessionQs.size()) {
            qIdx++;
            renderQuestion();
        } else {
            trySubmitExam();
        }
    }

    private void onChoiceSelected(int idx) {
        if (answeredCurrent) return;
        MathQuestion q = sessionQs.get(qIdx);

        if (isExamMode) {
            examAnswers[qIdx] = idx;
            SessionManager.saveExam(getContext(), currentExamIdx, Math.min(qIdx + 1, sessionQs.size() - 1),
                    remainingSec, sessionQs, examAnswers);
            if (qIdx + 1 < sessionQs.size()) {
                qIdx++;
                renderQuestion();
            } else {
                trySubmitExam();
            }
            return;
        }

        answeredCurrent = true;
        if (!isReviewMode) {
            MathStore.markSeen(getContext(), q.id);
        }

        animatePress(choiceBtns[idx]);
        boolean sfx = MathStore.isSfxEnabled(getContext());
        boolean correct = (idx == q.correctIdx);
        if (correct) {
            MathStore.markSolved(getContext(), q.id);
            MathStore.recordDailyActivity(getContext());
            if (q.topic == MathStore.TOPIC_PATTERNS) MathStore.markDailyQuestDone(getContext(), 0);
            if (q.topic == MathStore.TOPIC_GEOMETRY) MathStore.markDailyQuestDone(getContext(), 3);
            if (q.topic == MathStore.TOPIC_LOGIC) MathStore.markDailyQuestDone(getContext(), 4);
            earnedPoints += q.points;
            if (q.points == 3) c3Hit++;
            else if (q.points == 4) c4Hit++;
            else c5Hit++;
            quizMascot.setMood(MascotView.MOOD_CELEBRATE);
            if (!MathStore.isReducedMotion(getContext())) {
                particleView.burst(ParticleView.MODE_CELEBRATE, getWidth() * 0.5f, getHeight() * 0.42f);
            }
            SoundFx.playCorrect(sfx);
        } else {
            if (!isReviewMode) missedQs.add(q);
            quizMascot.setMood(MascotView.MOOD_ENCOURAGE);
            animateShake(choiceBtns[idx]);
            SoundFx.playEncourage(sfx);
        }

        for (int i = 0; i < 5; i++) {
            choiceBtns[i].setScaleX(1f);
            choiceBtns[i].setScaleY(1f);
            if (i == q.correctIdx) styleChoice(choiceBtns[i], 1, false);
            else if (i == idx) styleChoice(choiceBtns[i], 2, false);
            else styleChoice(choiceBtns[i], 0, false);
        }

        explainTitle.setText(correct
                ? "✓ Awesome! (+" + q.points + " pts)"
                : "🌟 Great Thinking! You were very close — Answer: " + (char) ('A' + q.correctIdx));
        explainTitle.setTextColor(correct ? 0xFF065F46 : 0xFFB45309);
        explainDiagramView.bindExplain(q);
        explainBody.setText("Step-by-step: " + q.explanation);
        explainCard.setVisibility(View.VISIBLE);
        explainCard.setAlpha(0f);
        explainCard.setTranslationY(dp(12));
        explainCard.animate().alpha(1f).translationY(0f).setDuration(180L).start();
        nextBtn.post(nextBtn::requestFocus);

        if (MathStore.isTtsEnabled(getContext())) {
            speak(q.explanation);
        }
    }

    private void trySubmitExam() {
        List<Integer> skipped = new ArrayList<>();
        for (int i = 0; i < sessionQs.size(); i++) {
            if (i >= examAnswers.length || examAnswers[i] < 0) skipped.add(i);
        }
        if (skipped.isEmpty()) {
            finalizeExamAndShowResult();
            return;
        }

        GradeConfig cfg = GradeConfig.getActive();
        examReviewTitle.setText("⚠️ " + skipped.size() + " Skipped Question" + (skipped.size() == 1 ? "" : "s"));
        if (cfg.recommendAttemptAll && !cfg.hasNegativeMarking) {
            examReviewMsg.setText(cfg.label + " has NO negative marking! Try every skipped question before submitting (or jump to one below):");
        } else {
            examReviewMsg.setText("You have unanswered questions. Jump back to answer them or submit anyway:");
        }

        examSkippedRow.removeAllViews();
        Context c = getContext();
        LinearLayout row = null;
        for (int k = 0; k < skipped.size(); k++) {
            if (k % 5 == 0) {
                row = new LinearLayout(c);
                row.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
                rlp.bottomMargin = dp(6);
                examSkippedRow.addView(row, rlp);
            }
            final int targetIdx = skipped.get(k);
            TextView qBtn = makePill("Q " + (targetIdx + 1), v -> {
                closeExamReviewOverlay();
                qIdx = targetIdx;
                renderQuestion();
            });
            qBtn.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams qlp = new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
            if (k % 5 < 4) qlp.rightMargin = dp(6);
            row.addView(qBtn, qlp);
        }

        setBackgroundFocusBlocked(true);
        examReviewOverlay.setVisibility(View.VISIBLE);
        examBackBtn.post(examBackBtn::requestFocus);
    }

    private void finalizeExamAndShowResult() {
        SessionManager.clearSavedExam(getContext());
        earnedPoints = 0;
        c3Hit = c4Hit = c5Hit = 0;
        missedQs.clear();
        for (int i = 0; i < sessionQs.size(); i++) {
            MathQuestion q = sessionQs.get(i);
            int ans = (i < examAnswers.length) ? examAnswers[i] : -1;
            if (ans == q.correctIdx) {
                earnedPoints += q.points;
                if (q.points == 3) c3Hit++;
                else if (q.points == 4) c4Hit++;
                else c5Hit++;
            } else {
                missedQs.add(q);
            }
        }
        finishSession();
    }

    private void advanceQuestion() {
        qIdx++;
        if (qIdx >= sessionQs.size()) {
            finishSession();
        } else {
            renderQuestion();
        }
    }

    private void finishSession() {
        uiState = STATE_RESULT;
        handler.removeCallbacks(timerTick);
        stopSpeaking();

        if (isExamMode && currentExamIdx >= 0) {
            MathStore.recordExamScore(getContext(), currentExamIdx, earnedPoints);
        }

        homeLayer.setVisibility(View.GONE);
        quizLayer.setVisibility(View.GONE);
        transitionIn(resultLayer);

        if (isReviewMode) {
            int fixed = c3Hit + c4Hit + c5Hit;
            resTitle.setText("Missed Questions Retry Complete!");
            resScore.setText("Fixed " + fixed + " / " + sessionQs.size());
            resFruitBanner.setVisibility(View.GONE);
            resBreakdown.setText("Original exam/practice score stays unchanged.\nRetrying missed problems builds mastery!");
            resReviewBtn.setVisibility(View.GONE);
            resAgainBtn.setVisibility(View.GONE);
            resHomeBtn.post(resHomeBtn::requestFocus);
            return;
        }

        resAgainBtn.setVisibility(View.VISIBLE);
        resTitle.setText(isDailyAdventure ? "🐉 Daily Adventure Complete!"
                : (isExamMode ? (currentExamIdx == 4 ? "Quick Sprint Complete!" : "Mock Exam Complete!") : "Practice Complete!"));
        resScore.setText(earnedPoints + " / " + maxPoints + " pts");

        if (isDailyAdventure) {
            MathStore.markDailyQuestDone(getContext(), 2);
        }

        int totalSolved = MathStore.getTotalSolvedCount(getContext());
        int oldFruits = FruitCatalog.countUnlocked(sessionStartSolved);
        int newFruits = FruitCatalog.countUnlocked(totalSolved);
        int rem = FruitCatalog.remainingForNext(totalSolved);

        resMascot.bind(totalSolved);
        resMascot.setMood(MascotView.MOOD_CELEBRATE);
        resFruitTree.setVisibility(View.VISIBLE);
        resFruitTree.bind(totalSolved, MathStore.getUnlockedDecorations(getContext()));
        if (!isExamMode && newFruits > oldFruits) {
            resFruitTree.animateNewestFruit();
            particleView.burst(ParticleView.MODE_FRUIT, getWidth() * 0.5f, getHeight() * 0.35f);
            SoundFx.playUnlock(MathStore.isSfxEnabled(getContext()));
        } else if (isExamMode || isDailyAdventure) {
            particleView.burst(ParticleView.MODE_MATH, getWidth() * 0.5f, getHeight() * 0.35f);
            SoundFx.playCorrect(MathStore.isSfxEnabled(getContext()));
        }

        boolean earnMysteryBox = isDailyAdventure || isExamMode || (newFruits > oldFruits);

        if (!isExamMode && newFruits > oldFruits) {
            FruitCatalog.Fruit unlocked = FruitCatalog.FRUITS[newFruits - 1];
            resFruitBanner.setText("✅ Great job! " + unlocked.emoji + " " + unlocked.name
                    + " Unlocked! (" + (rem == 0 ? "All 25 fruits grown!" : rem + " Qs to next fruit") + ")");
            resFruitBanner.setVisibility(View.VISIBLE);
        } else if (!isExamMode) {
            resFruitBanner.setText("🌳 " + newFruits + "/25 Fruits Grown · "
                    + (rem == 0 ? "Fruit Tree Complete!" : rem + " more solved Qs for next fruit"));
            resFruitBanner.setVisibility(View.VISIBLE);
        } else {
            resFruitBanner.setVisibility(View.GONE);
        }

        resBreakdown.setText(
                "Explorer: " + c3Hit + "/" + c3Tot
                        + "   ·   Adventure: " + c4Hit + "/" + c4Tot
                        + "   ·   Master: " + c5Hit + "/" + c5Tot
                        + "\nMissed: " + missedQs.size() + " question" + (missedQs.size() == 1 ? "" : "s")
        );

        resReviewBtn.setVisibility(missedQs.isEmpty() ? View.GONE : View.VISIBLE);
        View focusTarget = missedQs.isEmpty() ? resAgainBtn : resReviewBtn;
        focusTarget.post(focusTarget::requestFocus);

        if (earnMysteryBox) {
            showMysteryBoxPrompt();
        }
    }

    // -------------------------------------------------------------------------
    // SETTINGS HELPERS (Timer, Text Size, TTS, Conditions)
    // -------------------------------------------------------------------------
    private void cycleExamDuration() {
        int cur = MathStore.getExamDurationMin(getContext());
        int[] opts = MathStore.EXAM_DURATION_OPTIONS;
        int next = opts[0];
        for (int i = 0; i < opts.length; i++) {
            if (opts[i] == cur) {
                next = opts[(i + 1) % opts.length];
                break;
            }
        }
        MathStore.setExamDurationMin(getContext(), next);
        refreshSettingsLabels();
    }

    private void toggleExamConditions() {
        boolean next = !MathStore.isShowExamConditions(getContext());
        MathStore.setShowExamConditions(getContext(), next);
        refreshSettingsLabels();
        updateExamLabel();
        updateExamButtons();
    }

    private void adjustScale(int delta) {
        MathStore.setTextSizeLevel(getContext(), MathStore.getTextSizeLevel(getContext()) + delta);
        float scale = MathStore.getTextScale(getContext());
        for (int i = 0; i < scaledViews.size(); i++) {
            scaledViews.get(i).setTextSize(TypedValue.COMPLEX_UNIT_SP, scaledBaseSp.get(i) * scale);
        }
        diagramView.setTextScale(scale);
        explainDiagramView.setTextScale(scale);
        for (int t = 0; t < 6; t++) {
            List<MathQuestion> pool = MathBank.getTopicQuestions(t);
            worldCards[t].bind(MathStore.countSolvedInPool(getContext(), pool), pool.size(), scale);
        }
        updateScaleButtons();
    }

    private void toggleReducedMotion() {
        boolean next = !MathStore.isReducedMotion(getContext());
        MathStore.setReducedMotion(getContext(), next);
        notebookBackdrop.setAnimating(!next && (uiState == STATE_HOME || uiState == STATE_WELCOME));
        welcomeMascot.setAnimating(!next && uiState == STATE_WELCOME);
        quizMascot.setAnimating(!next && uiState == STATE_QUIZ);
        resMascot.setAnimating(!next && uiState == STATE_RESULT);
        refreshSettingsLabels();
    }

    private void updateScaleButtons() {
        int lvl = MathStore.getTextSizeLevel(getContext());
        float decAlpha = lvl > 0 ? 1.0f : 0.45f;
        float incAlpha = lvl < 4 ? 1.0f : 0.45f;
        if (setDecBtn != null) setDecBtn.setAlpha(decAlpha);
        if (setIncBtn != null) setIncBtn.setAlpha(incAlpha);
    }

    private void cycleVoicePreset() {
        int next = (MathStore.getVoicePreset(getContext()) + 1) % MathStore.VOICE_LABELS.length;
        MathStore.setVoicePreset(getContext(), next);
        applyVoicePreset();
        refreshSettingsLabels();
        speak("Hello! Let us solve math together.");
    }

    private void applyVoicePreset() {
        if (!ttsReady || tts == null) return;
        int preset = MathStore.getVoicePreset(getContext());
        if (preset == 1) {
            int res = tts.setLanguage(Locale.UK);
            if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts.setLanguage(Locale.US);
            }
            tts.setPitch(0.95f);
            tts.setSpeechRate(0.86f);
        } else if (preset == 2) {
            tts.setLanguage(Locale.US);
            tts.setPitch(1.22f);
            tts.setSpeechRate(0.90f);
        } else if (preset == 3) {
            tts.setLanguage(Locale.US);
            tts.setPitch(0.80f);
            tts.setSpeechRate(0.85f);
        } else {
            tts.setLanguage(Locale.US);
            tts.setPitch(0.96f);
            tts.setSpeechRate(0.86f);
        }
    }

    private void toggleTts() {
        boolean next = !MathStore.isTtsEnabled(getContext());
        MathStore.setTtsEnabled(getContext(), next);
        if (!next) {
            stopSpeaking();
        } else if (uiState == STATE_QUIZ && qIdx < sessionQs.size()) {
            speak(sessionQs.get(qIdx).prompt);
        }
        refreshSettingsLabels();
    }

    private void toggleSfx() {
        boolean next = !MathStore.isSfxEnabled(getContext());
        MathStore.setSfxEnabled(getContext(), next);
        if (next) SoundFx.playClick(true);
        refreshSettingsLabels();
    }

    private void updateTimerLabel() {
        int m = Math.max(0, remainingSec) / 60;
        int s = Math.max(0, remainingSec) % 60;
        quizTimerText.setText(String.format(Locale.US, "⏱ %02d:%02d", m, s));
        quizTimerText.setTextColor(remainingSec <= 120 ? 0xFFF87171 : 0xFFFBBF24);
    }

    private void speak(String text) {
        if (ttsReady && tts != null && text != null) {
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "mt_tts");
        }
    }

    private void stopSpeaking() {
        if (tts != null) tts.stop();
    }

    void releaseResources() {
        handler.removeCallbacksAndMessages(null);
        notebookBackdrop.setAnimating(false);
        welcomeMascot.setAnimating(false);
        quizMascot.setAnimating(false);
        resMascot.setAnimating(false);
        if (tts != null) {
            tts.stop();
            tts.shutdown();
            tts = null;
        }
    }

    // -------------------------------------------------------------------------
    // STYLING & FACTORY HELPERS
    // -------------------------------------------------------------------------
    private TextView makeText(int baseSp, int color, boolean bold) {
        TextView tv = new TextView(getContext());
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, baseSp * MathStore.getTextScale(getContext()));
        tv.setTextColor(color);
        tv.setIncludeFontPadding(false);
        tv.setTypeface(Typeface.create("sans-serif-medium", bold ? Typeface.BOLD : Typeface.NORMAL));
        scaledViews.add(tv);
        scaledBaseSp.add(baseSp);
        return tv;
    }

    private TextView makePill(String text, OnClickListener click) {
        TextView tv = makeText(13, Color.WHITE, true);
        tv.setText(text);
        tv.setPadding(dp(12), dp(7), dp(12), dp(7));
        tv.setElevation(dp(4));
        tv.setFocusable(true);
        tv.setFocusableInTouchMode(true);
        tv.setClickable(true);
        stylePill(tv, false);
        tv.setOnFocusChangeListener((v, hasFocus) -> {
            stylePill(tv, hasFocus);
            animateFocus(tv, hasFocus);
        });
        tv.setOnClickListener(click);
        return tv;
    }

    private TextView makePrimaryPill(String text, OnClickListener click) {
        TextView tv = makeText(14, 0xFF0F172A, true);
        tv.setText(text);
        tv.setPadding(dp(18), dp(9), dp(18), dp(9));
        tv.setElevation(dp(6));
        tv.setFocusable(true);
        tv.setFocusableInTouchMode(true);
        tv.setClickable(true);
        stylePrimaryPill(tv, false);
        tv.setOnFocusChangeListener((v, hasFocus) -> {
            stylePrimaryPill(tv, hasFocus);
            animateFocus(tv, hasFocus);
        });
        tv.setOnClickListener(click);
        return tv;
    }

    private void stylePill(TextView tv, boolean focused) {
        GradientDrawable d = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                focused ? new int[]{0xFF2D6657, 0xFF1F4B3F} : new int[]{0xFF1A3D34, 0xFF132D26}
        );
        d.setCornerRadius(dp(12));
        d.setStroke(dp(focused ? 2 : 1), focused ? 0xFFFBBF24 : 0x44FFFFFF);
        tv.setBackground(d);
    }

    private void stylePrimaryPill(TextView tv, boolean focused) {
        GradientDrawable d = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                focused ? new int[]{0xFFFDE047, 0xFFF59E0B} : new int[]{0xFFFBBF24, 0xFFD97706}
        );
        d.setCornerRadius(dp(12));
        d.setStroke(dp(focused ? 2 : 0), Color.WHITE);
        tv.setBackground(d);
    }

    private void styleChoice(TextView cb, int state, boolean focused) {
        GradientDrawable d;
        if (state == 1) { // correct
            d = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{0xFFDCFCE7, 0xFFBBF7D0});
            d.setStroke(dp(2), 0xFF16A34A);
            cb.setTextColor(0xFF14532D);
        } else if (state == 2) { // encouraging incorrect (warm amber, no harsh red)
            d = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{0xFFFEF3C7, 0xFFFDE68A});
            d.setStroke(dp(2), 0xFFD97706);
            cb.setTextColor(0xFF78350F);
        } else if (state == 3) { // exam selected
            d = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                    focused ? new int[]{0xFFFEF08A, 0xFFFDE047} : new int[]{0xFFDBEAFE, 0xFFBFDBFE});
            d.setStroke(dp(2), focused ? 0xFFD97706 : 0xFF2563EB);
            cb.setTextColor(0xFF1E293B);
        } else {
            d = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                    focused ? new int[]{0xFFFEF3C7, 0xFFFDE68A} : new int[]{0xFFFFFFFF, 0xFFF1F5F9});
            d.setStroke(dp(focused ? 3 : 1), focused ? 0xFFD97706 : 0xFFCBD5E1);
            cb.setTextColor(0xFF1E293B);
        }
        d.setCornerRadius(dp(14));
        cb.setBackground(d);
        cb.setElevation(dp(focused ? 10 : 4));
    }

    private void animateFocus(View v, boolean hasFocus) {
        float target = hasFocus ? 1.055f : 1.0f;
        v.animate().cancel();
        if (MathStore.isReducedMotion(getContext())) {
            v.setScaleX(target);
            v.setScaleY(target);
            v.setTranslationZ(hasFocus ? dp(10) : 0f);
            return;
        }
        v.animate()
                .scaleX(target)
                .scaleY(target)
                .translationZ(hasFocus ? dp(10) : 0f)
                .setDuration(130L)
                .setInterpolator(hasFocus ? new android.view.animation.OvershootInterpolator(1.6f)
                        : new android.view.animation.DecelerateInterpolator())
                .start();
    }

    private void transitionIn(View layer) {
        layer.animate().cancel();
        layer.setVisibility(View.VISIBLE);
        if (MathStore.isReducedMotion(getContext())) {
            layer.setAlpha(1f);
            layer.setTranslationY(0f);
            return;
        }
        layer.setAlpha(0f);
        layer.setTranslationY(dp(14));
        layer.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(180L)
                .setInterpolator(new android.view.animation.DecelerateInterpolator())
                .start();
    }

    private void animatePress(View v) {
        if (MathStore.isReducedMotion(getContext())) return;
        v.animate().cancel();
        v.setScaleX(0.94f);
        v.setScaleY(0.94f);
        v.animate().scaleX(1f).scaleY(1f).setDuration(140L)
                .setInterpolator(new android.view.animation.OvershootInterpolator(1.5f)).start();
    }

    private void animateShake(View v) {
        if (MathStore.isReducedMotion(getContext())) return;
        float dx = dp(7);
        android.animation.ObjectAnimator.ofFloat(v, "translationX", 0f, -dx, dx, -dx * 0.6f, dx * 0.6f, 0f)
                .setDuration(320L).start();
    }

    private void addSpacer(LinearLayout parent, int wDp) {
        parent.addView(new View(getContext()), new LinearLayout.LayoutParams(dp(wDp), 1));
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
