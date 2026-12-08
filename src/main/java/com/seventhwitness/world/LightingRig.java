package com.seventhwitness.world;

import com.jme3.asset.AssetManager;
import com.jme3.light.AmbientLight;
import com.jme3.light.DirectionalLight;
import com.jme3.light.PointLight;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;
import com.jme3.post.FilterPostProcessor;
import com.jme3.post.filters.BloomFilter;
import com.jme3.post.filters.FadeFilter;
import com.jme3.renderer.ViewPort;
import com.jme3.scene.Node;
import com.jme3.shadow.DirectionalLightShadowRenderer;
import com.seventhwitness.core.GameSettings;

import java.util.ArrayList;
import java.util.List;

/**
 * Configures atmospheric lighting, shadows, post-processing bloom, and screen fade transitions.
 */
public class LightingRig {
    private final AssetManager am;
    private final ViewPort viewPort;
    private final Node rootNode;

    private AmbientLight ambientLight;
    private DirectionalLight keyLight;
    private final List<PointLight> roomPointLights = new ArrayList<>();

    private DirectionalLightShadowRenderer shadowRenderer;
    private FilterPostProcessor fpp;
    private FadeFilter fadeFilter;

    public LightingRig(AssetManager am, ViewPort viewPort, Node rootNode) {
        this.am = am;
        this.viewPort = viewPort;
        this.rootNode = rootNode;
        initPostProcessing();
    }

    private void initPostProcessing() {
        fpp = new FilterPostProcessor(am);
        BloomFilter bloom = new BloomFilter(BloomFilter.GlowMode.Objects);
        bloom.setBlurScale(1.4f);
        bloom.setBloomIntensity(1.1f);
        fpp.addFilter(bloom);

        fadeFilter = new FadeFilter(0.9f);
        fpp.addFilter(fadeFilter);
        viewPort.addProcessor(fpp);
    }

    public void applyAtmosphere(ColorRGBA ambientColor, ColorRGBA keyColor, Vector3f keyDir, GameSettings settings) {
        clearSceneLights();

        ambientLight = new AmbientLight();
        ambientLight.setColor(ambientColor);
        rootNode.addLight(ambientLight);

        keyLight = new DirectionalLight();
        keyLight.setColor(keyColor);
        keyLight.setDirection(keyDir.normalize());
        rootNode.addLight(keyLight);

        updateShadowSettings(settings);
    }

    public void addPointLight(Vector3f pos, ColorRGBA color, float radius) {
        PointLight pl = new PointLight();
        pl.setPosition(pos);
        pl.setColor(color);
        pl.setRadius(radius);
        rootNode.addLight(pl);
        roomPointLights.add(pl);
    }

    public void clearSceneLights() {
        if (ambientLight != null) {
            rootNode.removeLight(ambientLight);
            ambientLight = null;
        }
        if (keyLight != null) {
            rootNode.removeLight(keyLight);
            keyLight = null;
        }
        for (PointLight pl : roomPointLights) {
            rootNode.removeLight(pl);
        }
        roomPointLights.clear();
    }

    public void updateShadowSettings(GameSettings settings) {
        if (shadowRenderer != null) {
            viewPort.removeProcessor(shadowRenderer);
            shadowRenderer = null;
        }
        if (settings != null && settings.isShadowsEnabled() && keyLight != null) {
            shadowRenderer = new DirectionalLightShadowRenderer(am, 1024, 2);
            shadowRenderer.setLight(keyLight);
            shadowRenderer.setShadowIntensity(0.45f);
            // Keep FPP last on viewport
            viewPort.removeProcessor(fpp);
            viewPort.addProcessor(shadowRenderer);
            viewPort.addProcessor(fpp);
        }
    }

    public void fadeIn() {
        if (fadeFilter != null) {
            fadeFilter.setValue(0f);
            fadeFilter.fadeIn();
        }
    }

    public void fadeOut() {
        if (fadeFilter != null) {
            fadeFilter.fadeOut();
        }
    }
}
