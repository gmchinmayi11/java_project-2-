package com.seventhwitness.ui;

import com.jme3.asset.AssetManager;
import com.jme3.font.BitmapFont;
import com.jme3.input.InputManager;
import com.jme3.input.KeyInput;
import com.jme3.input.MouseInput;
import com.jme3.input.RawInputListener;
import com.jme3.input.event.JoyAxisEvent;
import com.jme3.input.event.JoyButtonEvent;
import com.jme3.input.event.KeyInputEvent;
import com.jme3.input.event.MouseButtonEvent;
import com.jme3.input.event.MouseMotionEvent;
import com.jme3.input.event.TouchEvent;
import com.jme3.scene.Node;
import com.seventhwitness.core.GameManager;
import com.seventhwitness.core.GameState;

import java.util.ArrayList;
import java.util.List;

/**
 * Central UI coordinator owning all ten screens and routing jMonkeyEngine mouse/keyboard input.
 */
public class UIManager implements RawInputListener {
    private final GameManager gameManager;
    private final Node guiNode;
    private final InputManager inputManager;
    private final int screenW;
    private final int screenH;
    private final BitmapFont font;

    private final MainMenu mainMenu;
    private final IntroCinematicScreen introScreen;
    private final GameHUD gameHUD;
    private final DialogueScreen dialogueScreen;
    private final EvidenceInspectScreen evidenceInspectScreen;
    private final PuzzleScreen puzzleScreen;
    private final JournalScreen journalScreen;
    private final EvidenceBoardScreen evidenceBoardScreen;
    private final PauseMenu pauseMenu;
    private final EndingScreen endingScreen;

    private final List<UIWidget> activeWidgets = new ArrayList<>();
    private UITextField activeTextField;
    private float cursorX;
    private float cursorY;

    public UIManager(GameManager gm, AssetManager am, Node guiNode, InputManager inputManager, int screenW, int screenH) {
        this.gameManager = gm;
        this.guiNode = guiNode;
        this.inputManager = inputManager;
        this.screenW = screenW;
        this.screenH = screenH;
        this.font = UITheme.loadDefaultFont(am);

        this.mainMenu = new MainMenu(gm, am, font, screenW, screenH);
        this.introScreen = new IntroCinematicScreen(gm, am, font, screenW, screenH);
        this.gameHUD = new GameHUD(gm, am, font, screenW, screenH);
        this.dialogueScreen = new DialogueScreen(gm, am, font, screenW, screenH);
        this.evidenceInspectScreen = new EvidenceInspectScreen(gm, am, font, screenW, screenH);
        this.puzzleScreen = new PuzzleScreen(gm, am, font, screenW, screenH);
        this.journalScreen = new JournalScreen(gm, am, font, screenW, screenH);
        this.evidenceBoardScreen = new EvidenceBoardScreen(gm, am, font, screenW, screenH);
        this.pauseMenu = new PauseMenu(gm, am, font, screenW, screenH);
        this.endingScreen = new EndingScreen(gm, am, font, screenW, screenH);

        inputManager.addRawInputListener(this);
    }

    public void showState(GameState state) {
        guiNode.detachAllChildren();
        activeWidgets.clear();
        activeTextField = null;

        boolean cursorVisible = state != GameState.PLAYING;
        inputManager.setCursorVisible(cursorVisible);

        switch (state) {
            case MAIN_MENU -> {
                mainMenu.rebuild(activeWidgets);
                guiNode.attachChild(mainMenu.getRoot());
            }
            case INTRO_CINEMATIC -> {
                introScreen.rebuild(activeWidgets);
                guiNode.attachChild(introScreen.getRoot());
            }
            case PLAYING -> {
                gameHUD.rebuild();
                guiNode.attachChild(gameHUD.getRoot());
            }
            case DIALOGUE -> {
                gameHUD.rebuild();
                guiNode.attachChild(gameHUD.getRoot());
                dialogueScreen.rebuild(activeWidgets);
                guiNode.attachChild(dialogueScreen.getRoot());
            }
            case EVIDENCE_INSPECT -> {
                gameHUD.rebuild();
                guiNode.attachChild(gameHUD.getRoot());
                evidenceInspectScreen.rebuild(activeWidgets);
                guiNode.attachChild(evidenceInspectScreen.getRoot());
            }
            case PUZZLE -> {
                gameHUD.rebuild();
                guiNode.attachChild(gameHUD.getRoot());
                activeTextField = puzzleScreen.rebuild(activeWidgets);
                guiNode.attachChild(puzzleScreen.getRoot());
            }
            case JOURNAL -> {
                journalScreen.rebuild(activeWidgets);
                guiNode.attachChild(journalScreen.getRoot());
            }
            case EVIDENCE_BOARD -> {
                evidenceBoardScreen.rebuild(activeWidgets);
                guiNode.attachChild(evidenceBoardScreen.getRoot());
            }
            case PAUSE -> {
                gameHUD.rebuild();
                guiNode.attachChild(gameHUD.getRoot());
                pauseMenu.rebuild(activeWidgets);
                guiNode.attachChild(pauseMenu.getRoot());
            }
            case ENDING -> {
                endingScreen.rebuild(activeWidgets);
                guiNode.attachChild(endingScreen.getRoot());
            }
        }
    }

    public void update(float tpf) {
        if (gameManager.getState() == GameState.PLAYING) {
            gameHUD.update(tpf);
        }
    }

    public GameHUD getGameHUD() {
        return gameHUD;
    }

    public MainMenu getMainMenu() {
        return mainMenu;
    }

    public EvidenceInspectScreen getEvidenceInspectScreen() {
        return evidenceInspectScreen;
    }

    public PuzzleScreen getPuzzleScreen() {
        return puzzleScreen;
    }

    public JournalScreen getJournalScreen() {
        return journalScreen;
    }

    public PauseMenu getPauseMenu() {
        return pauseMenu;
    }

    public EndingScreen getEndingScreen() {
        return endingScreen;
    }

    @Override
    public void onMouseMotionEvent(MouseMotionEvent evt) {
        if (gameManager.getState() == GameState.PLAYING) {
            gameManager.getPlayerController().getCameraController()
                    .addLookDelta(evt.getDX(), evt.getDY(), gameManager.getSettings());
            return;
        }
        cursorX = evt.getX();
        cursorY = evt.getY();
        for (UIWidget w : activeWidgets) {
            w.setHovered(w.contains(cursorX, cursorY));
        }
    }

    @Override
    public void onMouseButtonEvent(MouseButtonEvent evt) {
        if (!evt.isPressed() || evt.getButtonIndex() != MouseInput.BUTTON_LEFT) {
            return;
        }
        if (gameManager.getState() == GameState.PLAYING) {
            return;
        }
        float mx = evt.getX();
        float my = evt.getY();
        for (int i = activeWidgets.size() - 1; i >= 0; i--) {
            UIWidget w = activeWidgets.get(i);
            if (w.contains(mx, my)) {
                gameManager.getAudioManager().playClick();
                w.onClick();
                break;
            }
        }
    }

    @Override
    public void onKeyEvent(KeyInputEvent evt) {
        if (!evt.isPressed()) {
            return;
        }
        GameState state = gameManager.getState();

        if (state == GameState.PUZZLE && activeTextField != null && activeTextField.isFocused()) {
            int key = evt.getKeyCode();
            if (key == KeyInput.KEY_BACK) {
                activeTextField.backspace();
                return;
            }
            if (key == KeyInput.KEY_RETURN || key == KeyInput.KEY_NUMPADENTER) {
                puzzleScreen.submitActiveText();
                return;
            }
            if (key == KeyInput.KEY_ESCAPE) {
                gameManager.closeOverlayToPlaying();
                return;
            }
            char c = evt.getKeyChar();
            if (c != '\0' && !Character.isISOControl(c)) {
                activeTextField.appendChar(c);
                return;
            }
        }

        if (state == GameState.DIALOGUE && (evt.getKeyCode() == KeyInput.KEY_SPACE || evt.getKeyCode() == KeyInput.KEY_RETURN)) {
            gameManager.advanceDialogue();
        }
    }

    @Override public void beginInput() {}
    @Override public void endInput() {}
    @Override public void onJoyAxisEvent(JoyAxisEvent evt) {}
    @Override public void onJoyButtonEvent(JoyButtonEvent evt) {}
    @Override public void onTouchEvent(TouchEvent evt) {}
}
