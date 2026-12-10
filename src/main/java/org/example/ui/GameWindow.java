package org.example.ui;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import org.example.game.GameAction;
import org.example.game.GameEngine;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Janela e navegação principal do jogo, implementadas com JavaFX. */
public final class GameWindow extends Application {
    private static final int FRAME_WIDTH = 1000;
    private static final int FRAME_HEIGHT = 760;

    private final GameEngine engine = new GameEngine();
    private final GameRenderer renderer = new GameRenderer();
    private final Set<GameAction> pressedActions = EnumSet.noneOf(GameAction.class);
    private final Map<KeyCode, GameAction> movementKeys = new HashMap<>();

    private Stage stage;
    private StackPane root;
    private Canvas canvas;
    private ScreenState screen = ScreenState.MENU;
    private AnimationTimer gameLoop;

    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;
        stage.setTitle("NEBULA // Duelo espacial");
        stage.setMinWidth(760);
        stage.setMinHeight(620);

        canvas = new Canvas(FRAME_WIDTH, FRAME_HEIGHT);
        root = new StackPane(canvas);
        root.setMinSize(760, 620);
        root.setStyle("-fx-background-color: #040814;");
        canvas.widthProperty().bind(root.widthProperty());
        canvas.heightProperty().bind(root.heightProperty());

        Scene scene = new Scene(root, FRAME_WIDTH, FRAME_HEIGHT, Color.web("#040814"));
        configureMovementKeys();
        configureKeyboard(scene);
        root.widthProperty().addListener((observable, oldValue, newValue) -> resizeEngine());
        root.heightProperty().addListener((observable, oldValue, newValue) -> resizeEngine());

        stage.setScene(scene);
        stage.show();
        resizeEngine();
        showScreen();
        startGameLoop();
        root.requestFocus();
    }

    private void configureMovementKeys() {
        movementKeys.put(KeyCode.LEFT, GameAction.MOVE_LEFT);
        movementKeys.put(KeyCode.A, GameAction.MOVE_LEFT);
        movementKeys.put(KeyCode.RIGHT, GameAction.MOVE_RIGHT);
        movementKeys.put(KeyCode.D, GameAction.MOVE_RIGHT);
        movementKeys.put(KeyCode.UP, GameAction.MOVE_UP);
        movementKeys.put(KeyCode.W, GameAction.MOVE_UP);
        movementKeys.put(KeyCode.DOWN, GameAction.MOVE_DOWN);
        movementKeys.put(KeyCode.S, GameAction.MOVE_DOWN);
        movementKeys.put(KeyCode.SPACE, GameAction.FIRE);
    }

    private void configureKeyboard(Scene scene) {
        scene.setOnKeyPressed(event -> {
            KeyCode key = event.getCode();
            if (key == KeyCode.F1 && screen == ScreenState.MENU) {
                setScreen(ScreenState.HELP);
                event.consume();
                return;
            }
            if (key == KeyCode.P || key == KeyCode.ESCAPE) {
                if (screen == ScreenState.PLAYING) setScreen(ScreenState.PAUSED);
                else if (screen == ScreenState.PAUSED) setScreen(ScreenState.PLAYING);
                else if (screen == ScreenState.HELP) setScreen(ScreenState.MENU);
                event.consume();
                return;
            }

            if (key == KeyCode.ENTER) {
                if (screen == ScreenState.MENU || screen == ScreenState.GAME_OVER) startNewGame();
                else if (screen == ScreenState.PAUSED) setScreen(ScreenState.PLAYING);
                else if (screen == ScreenState.HELP) setScreen(ScreenState.MENU);
            }

            if (screen == ScreenState.PLAYING) {
                GameAction action = movementKeys.get(key);
                if (action != null) pressedActions.add(action);
            }
        });
        scene.setOnKeyReleased(event -> {
            GameAction action = movementKeys.get(event.getCode());
            if (action != null) pressedActions.remove(action);
        });
    }

    private void startGameLoop() {
        gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (screen == ScreenState.PLAYING) {
                    engine.update(pressedActions.isEmpty()
                            ? EnumSet.noneOf(GameAction.class) : EnumSet.copyOf(pressedActions));
                    if (engine.isGameOver()) {
                        pressedActions.clear();
                        setScreen(ScreenState.GAME_OVER);
                    }
                }
                renderer.render(canvas.getGraphicsContext2D(), canvas.getWidth(), canvas.getHeight(), engine, screen);
            }
        };
        gameLoop.start();
    }

    private void resizeEngine() {
        if (root != null && root.getWidth() > 0 && root.getHeight() > 0) {
            engine.resize((int) root.getWidth(), (int) root.getHeight());
        }
    }

    private void startNewGame() {
        engine.restart();
        pressedActions.clear();
        setScreen(ScreenState.PLAYING);
    }

    private void setScreen(ScreenState next) {
        screen = next;
        if (screen != ScreenState.PLAYING) pressedActions.clear();
        showScreen();
    }

    private void showScreen() {
        root.getChildren().setAll(canvas);
        switch (screen) {
            case MENU -> root.getChildren().add(buildMenu());
            case HELP -> root.getChildren().add(buildHelp());
            case PLAYING -> { }
            case PAUSED -> root.getChildren().add(buildPauseMenu());
            case GAME_OVER -> root.getChildren().add(buildResultMenu());
        }
        root.requestFocus();
    }

    private VBox buildMenu() {
        VBox menu = createMenuPanel(380);
        Label title = heading("NEBULA", 54);
        title.setStyle("-fx-font-family: 'Consolas'; -fx-text-fill: #f5f4ff;"
                + "-fx-font-size: 54px; -fx-font-weight: bold; -fx-font-style: italic;"
                + "-fx-effect: dropshadow(gaussian, rgba(37, 158, 255, 0.95), 17, 0.42, 0, 0);");
        Label subtitle = subtitle("D U E L O   E S P A C I A L");
        menu.getChildren().addAll(title, subtitle, spacer(12));
        menu.getChildren().add(primaryButton("JOGAR", this::startNewGame));
        Button online = secondaryButton("JOGAR ONLINE", () -> { });
        online.setDisable(true);
        online.setOpacity(.62);
        online.setTooltip(new Tooltip("O modo online ainda não está implementado."));
        menu.getChildren().add(online);
        menu.getChildren().add(secondaryButton("SAIR", stage::close));
        menu.getChildren().add(hint("F1  CONTROLES     //     PARTIDA LOCAL"));
        return menu;
    }

    private VBox buildHelp() {
        VBox panel = createPanel(510);
        panel.getChildren().addAll(heading("CONTROLES", 32), subtitle("COMANDOS DA PARTIDA"), spacer(8));
        panel.getChildren().add(controlLine("MOVER A NAVE", "W A S D  ou  SETAS"));
        panel.getChildren().add(controlLine("DISPARAR", "ESPAÇO"));
        panel.getChildren().add(controlLine("PAUSAR / RETOMAR", "P  ou  ESC"));
        panel.getChildren().add(hint("A pausa conserva o estado atual da partida."));
        panel.getChildren().add(secondaryButton("VOLTAR AO MENU", () -> setScreen(ScreenState.MENU)));
        return panel;
    }

    private VBox buildPauseMenu() {
        VBox panel = createPanel(450);
        panel.getChildren().addAll(heading("PARTIDA PAUSADA", 31),
                subtitle("Seu progresso está guardado."), spacer(8));
        panel.getChildren().add(primaryButton("RETOMAR", () -> setScreen(ScreenState.PLAYING)));
        panel.getChildren().add(secondaryButton("VOLTAR AO MENU", () -> setScreen(ScreenState.MENU)));
        panel.getChildren().add(hint("Pressione P ou ESC para continuar"));
        return panel;
    }

    private VBox buildResultMenu() {
        boolean won = engine.getResult() == org.example.game.GameResult.PLAYER_WON;
        String accent = won ? "#64ffc1" : "#ff5d82";
        String glow = won ? "rgba(48, 255, 177, 0.62)" : "rgba(255, 56, 104, 0.62)";
        VBox panel = createPanel(500, accent, glow);
        Label resultHeading = heading(won ? "VITÓRIA" : "DERROTA", 42);
        resultHeading.setStyle("-fx-font-family: 'Consolas'; -fx-text-fill: " + accent + ";"
                + "-fx-font-size: 42px; -fx-font-weight: bold;"
                + "-fx-effect: dropshadow(gaussian, " + glow + ", 16, 0.28, 0, 0);");
        Label resultSubtitle = subtitle(won ? "SETOR PROTEGIDO" : "SUA NAVE FOI ABATIDA");
        resultSubtitle.setStyle("-fx-font-family: 'Consolas'; -fx-text-fill: " + accent + ";"
                + "-fx-font-size: 13px;");
        panel.getChildren().addAll(resultHeading, resultSubtitle, spacer(8));
        panel.getChildren().add(controlLine("PONTUAÇÃO", String.format("%05d", engine.getScore())));
        panel.getChildren().add(controlLine("TEMPO", engine.getElapsedSeconds() + " s"));
        panel.getChildren().add(primaryButton("NOVA PARTIDA", this::startNewGame));
        panel.getChildren().add(secondaryButton("VOLTAR AO MENU", () -> setScreen(ScreenState.MENU)));
        panel.getChildren().add(hint("ENTER inicia outra partida"));
        return panel;
    }

    private VBox createPanel(double width) {
        return createPanel(width, "#6878f4", "rgba(77, 83, 255, 0.60)");
    }

    private VBox createPanel(double width, String borderColor, String glowColor) {
        VBox panel = new VBox(16);
        panel.setAlignment(Pos.CENTER);
        panel.setMaxWidth(width);
        panel.setPadding(new Insets(34, 42, 34, 42));
        panel.setStyle("-fx-background-color: rgba(5, 7, 31, 0.91);"
                + "-fx-background-radius: 0;"
                + "-fx-border-color: " + borderColor + ";"
                + "-fx-border-width: 3;"
                + "-fx-border-radius: 0;"
                + "-fx-effect: dropshadow(gaussian, " + glowColor + ", 16, 0.16, 0, 0);");
        return panel;
    }

    private VBox createMenuPanel(double width) {
        VBox panel = new VBox(12);
        panel.setAlignment(Pos.CENTER);
        panel.setMaxWidth(width);
        panel.setPadding(new Insets(24));
        panel.setStyle("-fx-background-color: transparent;");
        return panel;
    }

    private Button primaryButton(String text, Runnable action) {
        Button button = new Button(text);
        styleButton(button, true);
        button.setOnAction(event -> action.run());
        return button;
    }

    private Button secondaryButton(String text, Runnable action) {
        Button button = new Button(text);
        styleButton(button, false);
        button.setOnAction(event -> action.run());
        return button;
    }

    private void styleButton(Button button, boolean primary) {
        String normal = primary
                ? "-fx-background-color: #101d61; -fx-border-color: #45dfff;"
                : "-fx-background-color: #10123f; -fx-border-color: #737bff;";
        String hover = primary
                ? "-fx-background-color: #12379b; -fx-border-color: #9bf5ff;"
                : "-fx-background-color: #25276a; -fx-border-color: #9ca3ff;";
        button.setMaxWidth(Double.MAX_VALUE);
        button.setPrefWidth(300);
        button.setMinHeight(primary ? 52 : 48);
        button.setStyle(normal + "-fx-text-fill: #f6f6ff; -fx-font-family: 'Consolas';"
                + "-fx-font-size: 18px; -fx-font-weight: bold; -fx-background-radius: 0;"
                + "-fx-border-radius: 0; -fx-border-width: 3; -fx-cursor: hand;"
                + (primary ? "-fx-effect: dropshadow(gaussian, rgba(15, 155, 255, 0.82), 10, 0.2, 0, 0);" : ""));
        button.setOnMouseEntered(event -> button.setStyle(hover
                + "-fx-text-fill: white; -fx-font-family: 'Consolas'; -fx-font-size: 18px;"
                + "-fx-font-weight: bold; -fx-background-radius: 0; -fx-border-radius: 0;"
                + "-fx-border-width: 3; -fx-cursor: hand;"));
        button.setOnMouseExited(event -> button.setStyle(normal
                + "-fx-text-fill: #f6f6ff; -fx-font-family: 'Consolas'; -fx-font-size: 18px;"
                + "-fx-font-weight: bold; -fx-background-radius: 0; -fx-border-radius: 0;"
                + "-fx-border-width: 3; -fx-cursor: hand;"));
    }

    private Label heading(String text, int size) {
        Label label = new Label(text);
        label.setStyle("-fx-font-family: 'Consolas'; -fx-text-fill: #63eaff; -fx-font-size: "
                + size + "px; -fx-font-weight: bold;"
                + "-fx-effect: dropshadow(gaussian, rgba(16, 193, 255, 0.55), 14, 0.25, 0, 0);");
        return label;
    }

    private Label subtitle(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-font-family: 'Consolas'; -fx-text-fill: #c3c5ff; -fx-font-size: 13px;");
        return label;
    }

    private Label hint(String text) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.setAlignment(Pos.CENTER);
        label.setStyle("-fx-font-family: 'Consolas'; -fx-text-fill: #9cb3e9; -fx-font-size: 12px;");
        return label;
    }

    private Label controlLine(String labelText, String valueText) {
        Label row = new Label(labelText + "     " + valueText);
        row.setMaxWidth(Double.MAX_VALUE);
        row.setPadding(new Insets(11, 14, 11, 14));
        row.setStyle("-fx-background-color: rgba(16, 24, 74, 0.86); -fx-background-radius: 0;"
                + "-fx-border-color: rgba(103, 121, 255, 0.7); -fx-border-width: 1;"
                + "-fx-text-fill: #e6f5ff; -fx-font-family: 'Consolas'; -fx-font-size: 13px;");
        return row;
    }

    private javafx.scene.Node spacer(double height) {
        javafx.scene.layout.Region region = new javafx.scene.layout.Region();
        region.setMinHeight(height);
        region.setPrefHeight(height);
        return region;
    }

    @Override
    public void stop() {
        if (gameLoop != null) gameLoop.stop();
    }
}
