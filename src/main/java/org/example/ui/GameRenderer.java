package org.example.ui;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import org.example.game.GameEngine;
import org.example.game.Projectile;
import org.example.game.Ship;

/** Desenha os cenários e a HUD do jogo em um Canvas JavaFX. */
public final class GameRenderer {
    private static final javafx.scene.paint.Color SPACE = javafx.scene.paint.Color.web("#040814");
    private final Image menuBackground = loadImage("/org/example/ui/nebula-menu.png");
    private final Image arenaBackground = loadImage("/org/example/ui/nebula-arena.png");

    public void render(GraphicsContext graphics, double width, double height,
                       GameEngine engine, ScreenState screen) {
        if (width <= 0 || height <= 0) return;
        graphics.clearRect(0, 0, width, height);
        graphics.setImageSmoothing(false);

        if (screen == ScreenState.MENU || screen == ScreenState.HELP) {
            drawBackground(graphics, menuBackground, width, height);
            return;
        }

        drawBackground(graphics, arenaBackground, width, height);
        drawArena(graphics, width, engine);
        drawDivider(graphics, width, engine.getArenaHeight());
        drawShip(graphics, engine.getPlayer(), false);
        drawShip(graphics, engine.getEnemy(), true);
        for (Projectile projectile : engine.getProjectiles()) drawProjectile(graphics, projectile);
        drawHud(graphics, width, height, engine);

        if (screen == ScreenState.PAUSED || screen == ScreenState.GAME_OVER) {
            graphics.setFill(javafx.scene.paint.Color.color(0.01, 0.025, 0.07, 0.76));
            graphics.fillRect(0, 0, width, height);
        }
    }

    private Image loadImage(String resourcePath) {
        var resource = GameRenderer.class.getResource(resourcePath);
        return resource == null ? null : new Image(resource.toExternalForm(), false);
    }

    private void drawBackground(GraphicsContext graphics, Image image, double width, double height) {
        if (image == null || image.isError()) {
            graphics.setFill(SPACE);
            graphics.fillRect(0, 0, width, height);
            return;
        }

        double scale = Math.max(width / image.getWidth(), height / image.getHeight());
        double drawnWidth = image.getWidth() * scale;
        double drawnHeight = image.getHeight() * scale;
        graphics.drawImage(image, (width - drawnWidth) / 2, (height - drawnHeight) / 2,
                drawnWidth, drawnHeight);
    }

    private void drawArena(GraphicsContext graphics, double width, GameEngine engine) {
        double arenaHeight = engine.getArenaHeight();
        graphics.setFill(javafx.scene.paint.Color.color(.03, .12, .3, .18));
        graphics.fillRect(0, 0, width, arenaHeight);
        graphics.setFill(javafx.scene.paint.Color.color(.28, .03, .24, .18));
        graphics.fillRect(0, arenaHeight, width, engine.getHeight() - arenaHeight);

        graphics.setStroke(javafx.scene.paint.Color.color(.25, .63, .98, .12));
        graphics.setLineWidth(1);
        for (double x = 0; x < width; x += 48) {
            graphics.strokeLine(x, 0, x - 96, arenaHeight);
            graphics.strokeLine(x, arenaHeight, x - 96, engine.getHeight());
        }
        for (double y = 84; y < engine.getHeight(); y += 64) graphics.strokeLine(0, y, width, y);
    }

    private void drawDivider(GraphicsContext graphics, double width, double y) {
        graphics.setFill(javafx.scene.paint.Color.color(.13, .55, 1, .26));
        graphics.fillRect(0, y - 5, width, 10);
        graphics.setFill(javafx.scene.paint.Color.web("#65dfff"));
        graphics.fillRect(0, y - 1, width, 2);
        graphics.setFill(javafx.scene.paint.Color.color(.6, .2, .85, .5));
        for (double x = 0; x < width; x += 18) graphics.fillRect(x, y - 5, 8, 1);
    }

    private void drawShip(GraphicsContext graphics, Ship ship, boolean enemy) {
        double x = ship.getX();
        double y = ship.getY();
        javafx.scene.paint.Color color = javafx.scene.paint.Color.rgb(
                ship.getColor().getRed(), ship.getColor().getGreen(), ship.getColor().getBlue());
        x = Math.round(x / 4) * 4;
        y = Math.round(y / 4) * 4;
        double direction = enemy ? -1 : 1;
        graphics.setFill(color);
        graphics.fillPolygon(new double[]{x, x + 20, x + 12, x + 8, x - 8, x - 12, x - 20},
                new double[]{y + direction * 24, y - direction * 12, y - direction * 12,
                        y - direction * 20, y - direction * 20, y - direction * 12, y - direction * 12}, 7);
        graphics.setFill(javafx.scene.paint.Color.WHITE);
        graphics.fillRect(x - 4, y - 4, 8, 8);
        graphics.setFill(javafx.scene.paint.Color.color(color.getRed(), color.getGreen(), color.getBlue(), .72));
        graphics.fillRect(x - 4, y + direction * 24, 8, 8);
    }

    private void drawProjectile(GraphicsContext graphics, Projectile projectile) {
        javafx.scene.paint.Color color = projectile.getOwner() == Projectile.Owner.PLAYER
                ? javafx.scene.paint.Color.web("#55efff") : javafx.scene.paint.Color.web("#ff477b");
        graphics.setFill(javafx.scene.paint.Color.color(color.getRed(), color.getGreen(), color.getBlue(), .38));
        graphics.fillRect(projectile.getX() - 6, projectile.getY() - 10, 12, 20);
        graphics.setFill(color);
        graphics.fillRect(projectile.getX() - 2, projectile.getY() - 7, 4, 14);
    }

    private void drawHud(GraphicsContext graphics, double width, double height, GameEngine engine) {
        graphics.setFill(javafx.scene.paint.Color.color(.01, .025, .09, .88));
        graphics.fillRect(18, 14, width - 36, 50);
        graphics.setStroke(javafx.scene.paint.Color.color(.15, .68, 1, .52));
        graphics.strokeRect(18, 14, width - 36, 50);

        graphics.setFill(javafx.scene.paint.Color.web("#82ecff"));
        graphics.setFont(javafx.scene.text.Font.font("Monospaced", javafx.scene.text.FontWeight.BOLD, 13));
        graphics.fillText("PONTOS: " + engine.getScore(), 38, 47);
        String timer = String.format("%02d:%02d", engine.getElapsedSeconds() / 60, engine.getElapsedSeconds() % 60);
        graphics.setFill(javafx.scene.paint.Color.WHITE);
        graphics.setFont(javafx.scene.text.Font.font("Monospaced", javafx.scene.text.FontWeight.BOLD, 19));
        graphics.fillText(timer, width / 2 - 29, 48);
        graphics.setFill(javafx.scene.paint.Color.web("#c7bdff"));
        graphics.setFont(javafx.scene.text.Font.font("Monospaced", javafx.scene.text.FontWeight.BOLD, 13));
        String mode = "DUELO LOCAL";
        graphics.fillText(mode, width - 38 - mode.length() * 8, 47);

        double panelWidth = Math.min(220, width * .32);
        drawHealthPanel(graphics, 24, 82, panelWidth, "JOGADOR // AZUL", engine.getPlayer(),
                javafx.scene.paint.Color.web("#43eaff"));
        drawHealthPanel(graphics, 24, engine.getArenaHeight() + 22, panelWidth,
                "RIVAL // VERMELHO", engine.getEnemy(), javafx.scene.paint.Color.web("#ff477b"));
        graphics.setFill(javafx.scene.paint.Color.color(.82, .89, 1, .82));
        graphics.setFont(javafx.scene.text.Font.font("Monospaced", 12));
        graphics.fillText("WASD / SETAS mover     ESPAÇO disparar     P / ESC pausar", 24, height - 18);
    }

    private void drawHealthPanel(GraphicsContext graphics, double x, double y, double width,
                                 String label, Ship ship, javafx.scene.paint.Color color) {
        double height = 58;
        graphics.setFill(javafx.scene.paint.Color.color(.015, .025, .09, .88));
        graphics.fillRect(x, y, width, height);
        graphics.setStroke(javafx.scene.paint.Color.color(color.getRed(), color.getGreen(), color.getBlue(), .88));
        graphics.setLineWidth(2);
        graphics.strokeRect(x, y, width, height);

        graphics.setFill(color);
        graphics.setFont(javafx.scene.text.Font.font("Monospaced", javafx.scene.text.FontWeight.BOLD, 12));
        graphics.fillText(label, x + 9, y + 19);
        String healthText = ship.getHealth() + "/100";
        graphics.setFill(javafx.scene.paint.Color.WHITE);
        graphics.setFont(javafx.scene.text.Font.font("Monospaced", javafx.scene.text.FontWeight.BOLD, 11));
        graphics.fillText("VIDA " + healthText, x + 9, y + 36);

        double barX = x + 9;
        double barY = y + 43;
        double barWidth = width - 18;
        graphics.setFill(javafx.scene.paint.Color.color(1, 1, 1, .17));
        graphics.fillRect(barX, barY, barWidth, 8);
        graphics.setFill(color);
        graphics.fillRect(barX, barY, barWidth * ship.getHealth() / 100.0, 8);
    }
}
