package com.moneymanager.util;

import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

import java.util.HashMap;
import java.util.Map;

/**
 * Utility class for managing scene navigation in JavaFX.
 * Stores scenes and allows switching between them.
 */
public class SceneNavigator {

    private static SceneNavigator instance;
    private final Map<String, Scene> scenes;
    private Stage primaryStage;
    private String currentScene;

    private SceneNavigator() {
        scenes = new HashMap<>();
    }

    /**
     * Gets the singleton instance of SceneNavigator.
     *
     * @return SceneNavigator instance
     */
    public static SceneNavigator getInstance() {
        if (instance == null) {
            instance = new SceneNavigator();
        }
        return instance;
    }

    /**
     * Initializes the navigator with the primary stage.
     *
     * @param stage the primary stage
     */
    public void initialize(Stage stage) {
        this.primaryStage = stage;
    }

    /**
     * Registers a scene with a name.
     *
     * @param name scene name/identifier
     * @param scene the JavaFX Scene
     */
    public void registerScene(String name, Scene scene) {
        scenes.put(name, scene);
    }

    /**
     * Registers a scene from a root pane.
     *
     * @param name scene name/identifier
     * @param root root pane of the scene
     * @param width scene width
     * @param height scene height
     */
    public void registerScene(String name, Pane root, double width, double height) {
        Scene scene = new Scene(root, width, height);
        registerScene(name, scene);
    }

    /**
     * Navigates to a registered scene.
     *
     * @param sceneName name of the scene to navigate to
     * @throws IllegalArgumentException if scene not found
     */
    public void navigateTo(String sceneName) {
        if (!scenes.containsKey(sceneName)) {
            throw new IllegalArgumentException("Scene '" + sceneName + "' not found.");
        }
        primaryStage.setScene(scenes.get(sceneName));
        currentScene = sceneName;
    }

    /**
     * Gets the currently displayed scene name.
     *
     * @return current scene name
     */
    public String getCurrentScene() {
        return currentScene;
    }

    /**
     * Gets a registered scene by name.
     *
     * @param sceneName scene name
     * @return the Scene or null if not found
     */
    public Scene getScene(String sceneName) {
        return scenes.get(sceneName);
    }

    /**
     * Checks if a scene is registered.
     *
     * @param sceneName scene name
     * @return true if registered
     */
    public boolean hasScene(String sceneName) {
        return scenes.containsKey(sceneName);
    }

    /**
     * Removes a registered scene.
     *
     * @param sceneName scene name
     */
    public void removeScene(String sceneName) {
        scenes.remove(sceneName);
    }

    /**
     * Gets the primary stage.
     *
     * @return primary stage
     */
    public Stage getPrimaryStage() {
        return primaryStage;
    }
}

