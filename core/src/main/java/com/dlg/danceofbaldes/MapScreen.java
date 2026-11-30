package com.dlg.danceofbaldes;

import com.badlogic.gdx.controllers.Controllers;
import com.badlogic.gdx.controllers.Controller;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.ScreenAdapter;

import java.util.ArrayList;

public class MapScreen extends ScreenAdapter {
    final DanceOfBlades game;

    Rectangle playerBounds = new Rectangle();
    Rectangle encounterBounds = new Rectangle();

    float charactX = 100f;
    float charactY = 100f;
    float speed = 250f;

    Texture playerTex;

    ArrayList<Encounter> encounters = new ArrayList<>();

    public MapScreen(DanceOfBlades gameP) {
        this.game = gameP;
        loadEncounters();
        this.playerTex = game.textures.get("perso.png");
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(Color.FOREST);

        manageMovement(delta);

        Encounter triggered = getCollidingEncounter();
        if (triggered != null) {
            game.setScreen(new CombatScreen(this.game, this, triggered));
            return;
        }

        game.batch.begin();
        game.batch.draw(playerTex, charactX, charactY);
        for (Encounter encounter : encounters) {
            if (!encounter.isDefeated()) {
                Texture encounterTexture = game.textures.get(encounter.getMapTexturePath());
                game.batch.draw(encounterTexture, encounter.mapX, encounter.mapY, encounter.mapSize, encounter.mapSize);
            }
        }
        game.batch.end();
    }

    private void loadEncounters() {
        EncounterBuilder builder = new EncounterBuilder();
        builder.setPos(300f, 100f);
        builder.addEnemy("default");
        encounters.add(builder.build());
    }

    private Encounter getCollidingEncounter() {
        playerBounds.set(charactX, charactY, playerTex.getWidth(), playerTex.getHeight());
        for (Encounter encounter : encounters) {
            if (!encounter.isDefeated()) {
                encounterBounds.set(encounter.mapX, encounter.mapY, encounter.mapSize, encounter.mapSize);
                if (playerBounds.overlaps(encounterBounds)) return encounter;
            }
        }
        return null;
    }

    private void manageMovement(float delta) {
        if(Controllers.getControllers().size > 0) {
            Controller ctrlr = Controllers.getControllers().first();
            float Xaxis = ctrlr.getAxis(ctrlr.getMapping().axisLeftX);
            float Yaxis = ctrlr.getAxis(ctrlr.getMapping().axisLeftY);

            if(Math.abs(Xaxis) > 0.15f) charactX += Xaxis * speed * delta;
            if(Math.abs(Yaxis) > 0.15f) charactY -= Yaxis * speed * delta;
        }
    }

    @Override
    public void dispose() {
        super.dispose();
    }
}
