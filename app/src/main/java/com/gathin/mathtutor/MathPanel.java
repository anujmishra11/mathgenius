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
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * Full-screen D-pad TV interface for Math Tutor (Math Kangaroo Grade 2).
 * Supports 6 Topic Practice sections (105 Qs each), 4 disjoint 24-Q Mock Exams (30-90m),
 * Quick 15m Sprint, Hint 1 + Visual Hint 2, Step-by-Step Explanations, A-/A+ scaling, and optional TTS.
 */
final class MathPanel extends FrameLayout {

    private static final int STATE_HOME = 0;
    private static final int STATE_QUIZ = 1;
    private static final int STATE_RESULT = 2;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Random rng = new Random();
    private TextToSpeech tts;
    private boolean ttsReady = false;

    private int uiState = STATE_HOME;
    private final List<TextView> scaledViews = new ArrayList<>();
    private final List<Integer> scaledBaseSp = new ArrayList<>();

    // Home views
    private LinearLayout homeLayer;
    private TextView coinsBadge;
    private TextView examTimeBtn;
    private TextView homeVoiceStyleBtn;
    private TextView homeTtsBtn;
    private TextView homeDecBtn;
    private TextView homeIncBtn;
    private final LinearLayout[] topicCards = new LinearLayout[6];
    private final TextView[] topicSubs = new TextView[6];
    private final View[] topicBars = new View[6];
    private final TextView[] examBtns = new TextView[5]; // 4 Full Exams + 1 Quick 15m
    private TextView lockNoticeBanner;

    // Quiz views
    private LinearLayout quizLayer;
    private TextView quizHeaderInfo;
    private TextView quizPointsBadge;
    private TextView quizTimerText;
    private TextView quizVoiceStyleBtn;
    private TextView quizTtsBtn;
    private TextView quizDecBtn;
    private TextView quizIncBtn;
    private TextView quizExitBtn;
    private MathDiagramView diagramView;
    private TextView promptView;
    private TextView readAgainBtn;
    private TextView hint1Btn;
    private TextView hint2Btn;
    private TextView hintBox;
    private final TextView[] choiceBtns = new TextView[5];
    private LinearLayout explainCard;
    private TextView explainTitle;
    private MathDiagramView explainDiagramView;
    private TextView explainBody;
    private TextView nextBtn;

    // Result views
    private LinearLayout resultLayer;
    private TextView resTitle;
    private TextView resScore;
    private TextView resBreakdown;
    private TextView resReviewBtn;
    private TextView resAgainBtn;
    private TextView resHomeBtn;

    // Session state
    private boolean isExamMode = false;
    private boolean isReviewMode = false;
    private int currentTopic = 0;
    private int currentExamIdx = -1; // 0..3 full, 4 sprint
    private List<MathQuestion> sessionQs = new ArrayList<>();
    private final List<MathQuestion> missedQs = new ArrayList<>();
    private int qIdx = 0;
    private int earnedPoints = 0;
    private int maxPoints = 0;
    private int c3Hit = 0, c4Hit = 0, c5Hit = 0;
    private int c3Tot = 0, c4Tot = 0, c5Tot = 0;
    private int remainingSec = 0;
    private boolean answeredCurrent = false;

    private final Runnable timerTick = new Runnable() {
        @Override
        public void run() {
            if (uiState != STATE_QUIZ || !isExamMode || isReviewMode) return;
            remainingSec--;
            updateTimerLabel();
            if (remainingSec <= 0) {
                finishSession();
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

        homeLayer = buildHomeLayer(context);
        quizLayer = buildQuizLayer(context);
        resultLayer = buildResultLayer(context);

        addView(homeLayer, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        addView(quizLayer, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        addView(resultLayer, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

        showHome();
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        if (event.getKeyCode() == KeyEvent.KEYCODE_BACK && event.getAction() == KeyEvent.ACTION_UP) {
            if (uiState == STATE_QUIZ || uiState == STATE_RESULT) {
                showHome();
                return true;
            }
        }
        return super.dispatchKeyEvent(event);
    }

    // -------------------------------------------------------------------------
    // HOME LAYER
    // -------------------------------------------------------------------------
    private LinearLayout buildHomeLayer(Context c) {
        LinearLayout root = new LinearLayout(c);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(44), dp(26), dp(44), dp(22));

        // Top Bar
        LinearLayout top = new LinearLayout(c);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(0, 0, 0, dp(16));

        TextView brand = makeText(25, 0xFFFAF7F0, true);
        brand.setTypeface(Typeface.create("serif", Typeface.BOLD));
        brand.setLetterSpacing(0.02f);
        brand.setText("🦘 Math Genius");
        top.addView(brand);

        addSpacer(top, 14);
        coinsBadge = makeText(13, 0xFFFBBF24, true);
        coinsBadge.setPadding(dp(12), dp(5), dp(12), dp(5));
        GradientDrawable cbg = new GradientDrawable();
        cbg.setCornerRadius(dp(14));
        cbg.setColor(0x22F59E0B);
        cbg.setStroke(dp(1), 0x66F59E0B);
        coinsBadge.setBackground(cbg);
        top.addView(coinsBadge);

        View flex = new View(c);
        top.addView(flex, new LinearLayout.LayoutParams(0, 1, 1f));

        examTimeBtn = makePill("", v -> cycleExamDuration());
        top.addView(examTimeBtn);
        addSpacer(top, 8);

        homeDecBtn = makePill("A-", v -> adjustScale(-1));
        top.addView(homeDecBtn);
        addSpacer(top, 6);

        homeIncBtn = makePill("A+", v -> adjustScale(1));
        top.addView(homeIncBtn);
        addSpacer(top, 8);

        homeVoiceStyleBtn = makePill("", v -> cycleVoicePreset());
        top.addView(homeVoiceStyleBtn);
        addSpacer(top, 6);

        homeTtsBtn = makePill("", v -> toggleTts());
        top.addView(homeTtsBtn);

        root.addView(top, new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        // Section Label: Practice
        TextView pracLbl = makeText(12, 0xFFA7C4BC, true);
        pracLbl.setLetterSpacing(0.06f);
        pracLbl.setText("PRACTICE BY TOPIC (GRADE 2 · 105 PROBLEMS EACH)");
        pracLbl.setPadding(0, 0, 0, dp(8));
        root.addView(pracLbl);

        // 3x2 Topic Cards
        for (int r = 0; r < 2; r++) {
            LinearLayout row = new LinearLayout(c);
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
            rlp.bottomMargin = dp(12);

            for (int col = 0; col < 3; col++) {
                final int topic = r * 3 + col;
                LinearLayout card = new LinearLayout(c);
                card.setOrientation(LinearLayout.VERTICAL);
                card.setPadding(dp(18), dp(12), dp(18), dp(12));
                card.setFocusable(true);
                card.setFocusableInTouchMode(true);
                card.setClickable(true);

                TextView tTitle = makeText(16, 0xFFFAF7F0, true);
                tTitle.setText(MathStore.TOPIC_ICONS[topic] + "  " + MathStore.TOPIC_TITLES[topic]);
                card.addView(tTitle);

                TextView tSub = makeText(12, 0xFFB8D4CC, false);
                tSub.setPadding(0, dp(5), 0, dp(6));
                card.addView(tSub);
                topicSubs[topic] = tSub;

                // Mini progress bar
                FrameLayout barTrack = new FrameLayout(c);
                GradientDrawable trackBg = new GradientDrawable();
                trackBg.setCornerRadius(dp(4));
                trackBg.setColor(0x33FFFFFF);
                barTrack.setBackground(trackBg);
                View barFill = new View(c);
                GradientDrawable fillBg = new GradientDrawable();
                fillBg.setCornerRadius(dp(4));
                fillBg.setColor(MathStore.TOPIC_ACCENTS[topic]);
                barFill.setBackground(fillBg);
                barTrack.addView(barFill, new FrameLayout.LayoutParams(0, dp(5)));
                card.addView(barTrack, new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, dp(5)));
                topicBars[topic] = barFill;

                styleTopicCard(card, topic, false);
                card.setOnFocusChangeListener((v, hasFocus) -> styleTopicCard(card, topic, hasFocus));
                card.setOnClickListener(v -> startPractice(topic));

                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, dp(90), 1f);
                if (col < 2) clp.rightMargin = dp(12);
                row.addView(card, clp);
                topicCards[topic] = card;
            }
            root.addView(row, rlp);
        }

        // Mock Exams Section
        TextView examLbl = makeText(12, 0xFFA7C4BC, true);
        examLbl.setLetterSpacing(0.06f);
        examLbl.setText("MOCK EXAMS (24 Qs · 96 PTS MAX) & QUICK SPRINT (RANDOM NON-EXAM)");
        examLbl.setPadding(0, dp(6), 0, dp(8));
        root.addView(examLbl);

        LinearLayout examRow = new LinearLayout(c);
        examRow.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < 5; i++) {
            final int eIdx = i;
            TextView eb = makePill("", v -> startExam(eIdx));
            eb.setGravity(Gravity.CENTER);
            eb.setPadding(dp(10), dp(10), dp(10), dp(10));
            LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
            if (i < 4) elp.rightMargin = dp(10);
            examRow.addView(eb, elp);
            examBtns[i] = eb;
        }
        root.addView(examRow, new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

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
        root.setPadding(dp(40), dp(20), dp(40), dp(18));

        // Top Bar
        LinearLayout top = new LinearLayout(c);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(0, 0, 0, dp(10));

        quizHeaderInfo = makeText(16, Color.WHITE, true);
        top.addView(quizHeaderInfo);

        addSpacer(top, 12);
        quizPointsBadge = makeText(12, 0xFF0F172A, true);
        quizPointsBadge.setPadding(dp(10), dp(4), dp(10), dp(4));
        top.addView(quizPointsBadge);

        addSpacer(top, 12);
        quizTimerText = makeText(14, 0xFFFBBF24, true);
        top.addView(quizTimerText);

        View flex = new View(c);
        top.addView(flex, new LinearLayout.LayoutParams(0, 1, 1f));

        quizDecBtn = makePill("A-", v -> adjustScale(-1));
        top.addView(quizDecBtn);
        addSpacer(top, 6);
        quizIncBtn = makePill("A+", v -> adjustScale(1));
        top.addView(quizIncBtn);
        addSpacer(top, 6);
        quizVoiceStyleBtn = makePill("", v -> cycleVoicePreset());
        top.addView(quizVoiceStyleBtn);
        addSpacer(top, 6);
        quizTtsBtn = makePill("", v -> toggleTts());
        top.addView(quizTtsBtn);
        addSpacer(top, 6);
        quizExitBtn = makePill("✕ Exit", v -> showHome());
        top.addView(quizExitBtn);

        root.addView(top, new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        // Scrollable Stage Card
        ScrollView scroll = new ScrollView(c);
        scroll.setVerticalScrollBarEnabled(false);

        LinearLayout card = new LinearLayout(c);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(26), dp(18), dp(26), dp(18));
        GradientDrawable cbg = new GradientDrawable();
        cbg.setColor(0xFFFAF7F0); // Warm cream contest paper
        cbg.setCornerRadius(dp(18));
        cbg.setStroke(dp(2), 0xFFD6CEBF);
        card.setBackground(cbg);

        // Visual Diagram inside chalkboard inset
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

        // Prompt in editorial serif ink
        promptView = makeText(18, 0xFF1E293B, true);
        promptView.setTypeface(Typeface.create("serif", Typeface.BOLD));
        promptView.setSingleLine(false);
        promptView.setMaxLines(4);
        promptView.setPadding(0, 0, 0, dp(10));
        card.addView(promptView);

        // Hint 1 & Hint 2 & Read Row
        LinearLayout hintRow = new LinearLayout(c);
        hintRow.setOrientation(LinearLayout.HORIZONTAL);
        hintRow.setPadding(0, 0, 0, dp(8));

        readAgainBtn = makePill("🔊 Read", v -> {
            if (qIdx < sessionQs.size()) speak(sessionQs.get(qIdx).prompt);
        });
        LinearLayout.LayoutParams rblp = new LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        rblp.rightMargin = dp(10);
        hintRow.addView(readAgainBtn, rblp);

        hint1Btn = makePill("💡 Hint 1 (Concept)", v -> showHint(1));
        LinearLayout.LayoutParams h1lp = new LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        h1lp.rightMargin = dp(10);
        hintRow.addView(hint1Btn, h1lp);

        hint2Btn = makePill("🔍 Hint 2 (Visual Guide)", v -> showHint(2));
        hintRow.addView(hint2Btn);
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

        // 5 Choices (A-E) in 2 clean rows: A B C, then D E
        String[] letters = {"A", "B", "C", "D", "E"};
        LinearLayout row1 = new LinearLayout(c);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams r1lp = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        r1lp.bottomMargin = dp(8);

        LinearLayout row2 = new LinearLayout(c);
        row2.setOrientation(LinearLayout.HORIZONTAL);

        for (int i = 0; i < 5; i++) {
            final int idx = i;
            TextView cb = makeText(15, 0xFF1E293B, true);
            cb.setSingleLine(false);
            cb.setMaxLines(2);
            cb.setEllipsize(TextUtils.TruncateAt.END);
            cb.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
            cb.setPadding(dp(14), dp(10), dp(14), dp(10));
            cb.setMinHeight(dp(46));
            cb.setFocusable(true);
            cb.setFocusableInTouchMode(true);
            cb.setClickable(true);
            cb.setTag(letters[i]);
            styleChoice(cb, 0, false);
            cb.setOnFocusChangeListener((v, hasFocus) -> {
                if (!answeredCurrent) styleChoice(cb, 0, hasFocus);
            });
            cb.setOnClickListener(v -> onChoiceSelected(idx));
            choiceBtns[i] = cb;

            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
            if (i < 3) {
                if (i < 2) clp.rightMargin = dp(10);
                row1.addView(cb, clp);
            } else {
                if (i == 3) clp.rightMargin = dp(10);
                row2.addView(cb, clp);
            }
        }
        card.addView(row1, r1lp);
        card.addView(row2, new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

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
        root.setPadding(dp(48), dp(32), dp(48), dp(32));

        LinearLayout card = new LinearLayout(c);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setPadding(dp(34), dp(28), dp(34), dp(28));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xEE17362E);
        bg.setCornerRadius(dp(22));
        bg.setStroke(dp(2), 0x88F59E0B);
        card.setBackground(bg);

        resTitle = makeText(24, 0xFFFAF7F0, true);
        resTitle.setTypeface(Typeface.create("serif", Typeface.BOLD));
        card.addView(resTitle);

        resScore = makeText(34, 0xFFFBBF24, true);
        resScore.setPadding(0, dp(10), 0, dp(6));
        card.addView(resScore);

        resBreakdown = makeText(14, 0xFFCBD5E1, false);
        resBreakdown.setGravity(Gravity.CENTER);
        resBreakdown.setSingleLine(false);
        resBreakdown.setPadding(0, 0, 0, dp(20));
        card.addView(resBreakdown);

        LinearLayout btnRow = new LinearLayout(c);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        btnRow.setGravity(Gravity.CENTER);

        resReviewBtn = makePrimaryPill("Review Missed", v -> startReviewMissed());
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
        root.addView(card, new LinearLayout.LayoutParams(dp(640), LayoutParams.WRAP_CONTENT));
        return root;
    }

    // -------------------------------------------------------------------------
    // NAVIGATION & GAME FLOW
    // -------------------------------------------------------------------------
    private void showHome() {
        uiState = STATE_HOME;
        handler.removeCallbacks(timerTick);
        stopSpeaking();

        homeLayer.setVisibility(View.VISIBLE);
        quizLayer.setVisibility(View.GONE);
        resultLayer.setVisibility(View.GONE);

        coinsBadge.setText("★ " + MathStore.getCoins(getContext()) + " pts");
        examTimeBtn.setText("⏱ Exam: " + MathStore.getExamDurationMin(getContext()) + "m ▾");
        updateTtsButtons();
        updateScaleButtons();

        lockNoticeBanner.setVisibility(View.GONE);
        int lowestSolved = MathStore.getLowestSectionSolved(getContext());

        for (int t = 0; t < 6; t++) {
            List<MathQuestion> pool = MathBank.getTopicQuestions(t);
            int seen = MathStore.countSeenInPool(getContext(), pool);
            topicSubs[t].setText(seen + " / " + pool.size() + " solved");
            final int fSeen = seen;
            final int fTotal = Math.max(1, pool.size());
            final View bar = topicBars[t];
            bar.post(() -> {
                View parent = (View) bar.getParent();
                if (parent != null && parent.getWidth() > 0) {
                    int fillW = Math.round(parent.getWidth() * Math.min(1f, (float) fSeen / fTotal));
                    FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) bar.getLayoutParams();
                    lp.width = fillW;
                    bar.setLayoutParams(lp);
                }
            });
        }

        for (int e = 0; e < 4; e++) {
            boolean unlocked = MathStore.isExamUnlocked(getContext(), e);
            int req = MathStore.getExamRequiredSolved(e);
            if (!unlocked) {
                examBtns[e].setText("🔒 Exam " + (e + 1) + "\nNeed " + req + "/sec (" + lowestSolved + ")");
                examBtns[e].setAlpha(0.65f);
            } else {
                int best = MathStore.getBestExamScore(getContext(), e);
                examBtns[e].setText("Exam " + (e + 1) + "\n" + (best >= 0 ? best + "/96 pts" : "24 Qs"));
                examBtns[e].setAlpha(1.0f);
            }
        }
        int bestSprint = MathStore.getBestExamScore(getContext(), 4);
        examBtns[4].setText("⚡ Quick 15m\n" + (bestSprint >= 0 ? bestSprint + " pts" : "10 Qs"));
        examBtns[4].setAlpha(1.0f);

        topicCards[0].post(topicCards[0]::requestFocus);
    }

    private void startPractice(int topic) {
        isExamMode = false;
        isReviewMode = false;
        currentTopic = topic;
        sessionQs = MathBank.buildPracticeSet(topic, MathStore.getSeenIds(getContext()), 10, rng);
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
        if (!isReviewMode) missedQs.clear();

        for (MathQuestion q : sessionQs) {
            maxPoints += q.points;
            if (q.points == 3) c3Tot++;
            else if (q.points == 4) c4Tot++;
            else c5Tot++;
        }

        homeLayer.setVisibility(View.GONE);
        quizLayer.setVisibility(View.VISIBLE);
        resultLayer.setVisibility(View.GONE);
        updateTtsButtons();
        updateScaleButtons();
        renderQuestion();
    }

    private void renderQuestion() {
        MathQuestion q = sessionQs.get(qIdx);
        answeredCurrent = false;

        String prefix = isReviewMode ? "Review " : (isExamMode ? (currentExamIdx == 4 ? "Quick Sprint · " : "Exam " + (currentExamIdx + 1) + " · ") : MathStore.TOPIC_ICONS[currentTopic] + " ");
        quizHeaderInfo.setText(prefix + "Q " + (qIdx + 1) + " / " + sessionQs.size());

        quizPointsBadge.setText(q.points + " pts");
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

        // Hints always available in Practice & Review; hidden during timed Exam
        boolean allowHints = !isExamMode;
        hint1Btn.setVisibility(allowHints ? View.VISIBLE : View.GONE);
        hint2Btn.setVisibility(allowHints ? View.VISIBLE : View.GONE);
        hintBox.setVisibility(View.GONE);
        explainCard.setVisibility(View.GONE);

        String[] letters = {"A", "B", "C", "D", "E"};
        for (int i = 0; i < 5; i++) {
            choiceBtns[i].setText(letters[i] + ")  " + q.choices[i]);
            choiceBtns[i].setFocusable(true);
            styleChoice(choiceBtns[i], 0, i == 0);
        }
        choiceBtns[0].post(choiceBtns[0]::requestFocus);

        if (MathStore.isTtsEnabled(getContext())) {
            speak(q.prompt);
        }
    }

    private void showHint(int level) {
        MathQuestion q = sessionQs.get(qIdx);
        String text = (level == 1) ? ("💡 Hint 1: " + q.hint1) : ("🔍 Hint 2: " + q.hint2);
        hintBox.setText(text);
        hintBox.setVisibility(View.VISIBLE);
        if (level == 2) {
            diagramView.setVisualHint(true);
        }
        if (MathStore.isTtsEnabled(getContext())) {
            speak(level == 1 ? q.hint1 : q.hint2);
        }
    }

    private void onChoiceSelected(int idx) {
        if (answeredCurrent) return;
        answeredCurrent = true;
        MathQuestion q = sessionQs.get(qIdx);
        // Only section practice counts toward the 6-section exam unlock progress
        if (!isExamMode && !isReviewMode) {
            MathStore.markSeen(getContext(), q.id);
        }

        boolean correct = (idx == q.correctIdx);
        if (correct) {
            earnedPoints += q.points;
            MathStore.addCoins(getContext(), q.points);
            if (q.points == 3) c3Hit++;
            else if (q.points == 4) c4Hit++;
            else c5Hit++;
        } else if (!isReviewMode) {
            missedQs.add(q);
        }

        if (isExamMode) {
            // Timed exam advances right to next question (review comes at end)
            advanceQuestion();
            return;
        }

        for (int i = 0; i < 5; i++) {
            if (i == q.correctIdx) styleChoice(choiceBtns[i], 1, false);
            else if (i == idx) styleChoice(choiceBtns[i], 2, false);
            else styleChoice(choiceBtns[i], 0, false);
        }

        explainTitle.setText(correct ? "✓ Correct! (+" + q.points + " pts)" : "✕ Not quite — Correct: " + (char) ('A' + q.correctIdx));
        explainTitle.setTextColor(correct ? 0xFF065F46 : 0xFFB91C1C);
        explainDiagramView.bindExplain(q);
        explainBody.setText("Step-by-step: " + q.explanation);
        explainCard.setVisibility(View.VISIBLE);
        nextBtn.post(nextBtn::requestFocus);

        if (MathStore.isTtsEnabled(getContext())) {
            speak(q.explanation);
        }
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
        resultLayer.setVisibility(View.VISIBLE);

        resTitle.setText(isExamMode ? "Mock Exam Complete!" : (isReviewMode ? "Review Complete!" : "Practice Complete!"));
        resScore.setText(earnedPoints + " / " + maxPoints + " pts");
        resBreakdown.setText(
                "3-pt: " + c3Hit + "/" + c3Tot
                        + "   ·   4-pt: " + c4Hit + "/" + c4Tot
                        + "   ·   5-pt: " + c5Hit + "/" + c5Tot
                        + "\nMissed: " + missedQs.size() + " question" + (missedQs.size() == 1 ? "" : "s")
        );

        resReviewBtn.setVisibility(missedQs.isEmpty() ? View.GONE : View.VISIBLE);
        View focusTarget = missedQs.isEmpty() ? resAgainBtn : resReviewBtn;
        focusTarget.post(focusTarget::requestFocus);
    }

    // -------------------------------------------------------------------------
    // SETTINGS HELPERS (Timer, Text Size, TTS)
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
        examTimeBtn.setText("⏱ Exam: " + next + "m ▾");
    }

    private void adjustScale(int delta) {
        MathStore.setTextSizeLevel(getContext(), MathStore.getTextSizeLevel(getContext()) + delta);
        float scale = MathStore.getTextScale(getContext());
        for (int i = 0; i < scaledViews.size(); i++) {
            scaledViews.get(i).setTextSize(TypedValue.COMPLEX_UNIT_SP, scaledBaseSp.get(i) * scale);
        }
        updateScaleButtons();
    }

    private void updateScaleButtons() {
        int lvl = MathStore.getTextSizeLevel(getContext());
        float decAlpha = lvl > 0 ? 1.0f : 0.45f;
        float incAlpha = lvl < 4 ? 1.0f : 0.45f;
        if (homeDecBtn != null) homeDecBtn.setAlpha(decAlpha);
        if (homeIncBtn != null) homeIncBtn.setAlpha(incAlpha);
        if (quizDecBtn != null) quizDecBtn.setAlpha(decAlpha);
        if (quizIncBtn != null) quizIncBtn.setAlpha(incAlpha);
    }

    private void cycleVoicePreset() {
        int next = (MathStore.getVoicePreset(getContext()) + 1) % MathStore.VOICE_LABELS.length;
        MathStore.setVoicePreset(getContext(), next);
        applyVoicePreset();
        updateTtsButtons();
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
        updateTtsButtons();
    }

    private void updateTtsButtons() {
        boolean on = MathStore.isTtsEnabled(getContext());
        String lbl = on ? "🔊 Voice: ON" : "🔇 Voice: OFF";
        String styleLbl = "🎙 " + MathStore.VOICE_LABELS[MathStore.getVoicePreset(getContext())] + " ▾";
        if (homeTtsBtn != null) homeTtsBtn.setText(lbl);
        if (quizTtsBtn != null) quizTtsBtn.setText(lbl);
        if (homeVoiceStyleBtn != null) homeVoiceStyleBtn.setText(styleLbl);
        if (quizVoiceStyleBtn != null) quizVoiceStyleBtn.setText(styleLbl);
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
        tv.setFocusable(true);
        tv.setFocusableInTouchMode(true);
        tv.setClickable(true);
        stylePill(tv, false);
        tv.setOnFocusChangeListener((v, hasFocus) -> stylePill(tv, hasFocus));
        tv.setOnClickListener(click);
        return tv;
    }

    private TextView makePrimaryPill(String text, OnClickListener click) {
        TextView tv = makeText(14, 0xFF0F172A, true);
        tv.setText(text);
        tv.setPadding(dp(18), dp(9), dp(18), dp(9));
        tv.setFocusable(true);
        tv.setFocusableInTouchMode(true);
        tv.setClickable(true);
        stylePrimaryPill(tv, false);
        tv.setOnFocusChangeListener((v, hasFocus) -> stylePrimaryPill(tv, hasFocus));
        tv.setOnClickListener(click);
        return tv;
    }

    private void stylePill(TextView tv, boolean focused) {
        GradientDrawable d = new GradientDrawable();
        d.setCornerRadius(dp(12));
        d.setColor(focused ? 0xFF285549 : 0xFF17362E);
        d.setStroke(dp(focused ? 2 : 1), focused ? 0xFFFBBF24 : 0x44FFFFFF);
        tv.setBackground(d);
    }

    private void stylePrimaryPill(TextView tv, boolean focused) {
        GradientDrawable d = new GradientDrawable();
        d.setCornerRadius(dp(12));
        d.setColor(focused ? 0xFFFCD34D : 0xFFF59E0B);
        d.setStroke(dp(focused ? 2 : 0), 0xFF1E293B);
        tv.setBackground(d);
    }

    private void styleTopicCard(LinearLayout card, int topic, boolean focused) {
        int accent = MathStore.TOPIC_ACCENTS[topic];
        GradientDrawable d = new GradientDrawable();
        d.setCornerRadius(dp(16));
        d.setColor(focused ? 0xFF214A3F : 0xE617362E);
        d.setStroke(dp(focused ? 2 : 1), focused ? 0xFFFBBF24 : (accent & 0x88FFFFFF));
        card.setBackground(d);
    }

    private void styleChoice(TextView cb, int state, boolean focused) {
        GradientDrawable d = new GradientDrawable();
        d.setCornerRadius(dp(12));
        if (state == 1) { // correct
            d.setColor(0xFFDCFCE7);
            d.setStroke(dp(2), 0xFF16A34A);
            cb.setTextColor(0xFF14532D);
        } else if (state == 2) { // wrong
            d.setColor(0xFFFEE2E2);
            d.setStroke(dp(2), 0xFFDC2626);
            cb.setTextColor(0xFF7F1D1D);
        } else {
            d.setColor(focused ? 0xFFFEF3C7 : 0xFFFFFFFF);
            d.setStroke(dp(focused ? 2 : 1), focused ? 0xFFD97706 : 0xFFCBD5E1);
            cb.setTextColor(0xFF1E293B);
        }
        cb.setBackground(d);
    }

    private void addSpacer(LinearLayout parent, int wDp) {
        parent.addView(new View(getContext()), new LinearLayout.LayoutParams(dp(wDp), 1));
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
