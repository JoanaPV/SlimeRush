package io.github.slime_game;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public class MenuInicio implements Screen {

    private Stage stage;
    private Main game;
    private Texture fondoTexture;
    private Texture botonTexture;
    private BitmapFont font;

    public MenuInicio(Main game) {
        this.game = game;
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        boolean esMovil = (Gdx.app.getType() == Application.ApplicationType.Android);

        font = new BitmapFont();
        font.getData().setScale(esMovil ? 4f : 2f);

        // --- FONDO DE PANTALLA ---
        fondoTexture = new Texture(Gdx.files.internal("fondos/menuinicio.jpg"));
        Image fondoImg = new Image(fondoTexture);
        fondoImg.setSize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        fondoImg.setPosition(0, 0);
        stage.addActor(fondoImg);

        // --- TÍTULO ---
        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = font;
        labelStyle.fontColor = Color.YELLOW;

        Label titulo = new Label("SLIME RUSH", labelStyle);
        titulo.setWidth(Gdx.graphics.getWidth());
        titulo.setAlignment(Align.center);
        titulo.setPosition(0, Gdx.graphics.getHeight() - (esMovil ? 200 : 100));
        stage.addActor(titulo);

        // --- BOTÓN START CON IMAGEN PERSONALIZADA ---
        botonTexture = new Texture(Gdx.files.internal("boton.png"));
        TextButton.TextButtonStyle textButtonStyle = new TextButton.TextButtonStyle();
        textButtonStyle.font = font;
        textButtonStyle.up = new TextureRegionDrawable(botonTexture);
        // Al pulsar, podemos tintar un poco la imagen para que se note el clic
        textButtonStyle.down = new TextureRegionDrawable(botonTexture).tint(Color.LIGHT_GRAY);

        textButtonStyle.fontColor = Color.WHITE;

        TextButton startButton = new TextButton("START", textButtonStyle);

        float btnWidth = esMovil ? 450 : 250;
        float btnHeight = esMovil ? 150 : 80;
        startButton.setSize(btnWidth, btnHeight);

        startButton.setPosition(
            (Gdx.graphics.getWidth() - btnWidth) / 2f,
            Gdx.graphics.getHeight() / 2f - (btnHeight / 2f)
        );

        startButton.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.iniciarJuego();
            }
        });
        stage.addActor(startButton);

        // --- COPYRIGHT ---
        Label copyright = new Label("(C) 2026 Creadora: Joana Perello", labelStyle);
        copyright.setFontScale(esMovil ? 0.8f : 1.0f);
        copyright.setWidth(Gdx.graphics.getWidth());
        copyright.setAlignment(Align.center);
        copyright.setPosition(0, 30);
        stage.addActor(copyright);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override public void show() { Gdx.input.setInputProcessor(stage); }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    public Stage getStage() { return stage; }

    @Override
    public void dispose() {
        stage.dispose();
        if (font != null) font.dispose();
        if (fondoTexture != null) fondoTexture.dispose();
        if (botonTexture != null) botonTexture.dispose();
    }
}
