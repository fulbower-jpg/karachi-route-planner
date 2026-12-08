package com.krp.ui;

import com.krp.ds.MyLinkedList;
import com.krp.ds.Trie;
import javafx.geometry.Side;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.CustomMenuItem;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

// JavaFX TextField with Trie-powered autocomplete dropdown
public class AutocompleteTextField extends TextField {

    private final Trie trie;
    private final ContextMenu suggestionsPopup;

    public AutocompleteTextField(Trie trie) {
        this.trie = trie;
        this.suggestionsPopup = new ContextMenu();
        this.suggestionsPopup.setAutoHide(true);

        // Listen for typing events
        textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == null || newValue.trim().isEmpty()) {
                suggestionsPopup.hide();
            } else {
                showSuggestions(newValue.trim());
            }
        });

        // Hide popup when losing focus
        focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) {
                suggestionsPopup.hide();
            }
        });
    }

    private void showSuggestions(String prefix) {
        MyLinkedList<String> matches = trie.getWordsWithPrefix(prefix);
        suggestionsPopup.getItems().clear();

        if (matches.isEmpty() || (matches.size() == 1 && matches.get(0).equalsIgnoreCase(prefix))) {
            suggestionsPopup.hide();
            return;
        }

        int count = 0;
        for (String match : matches) {
            if (count++ >= 8) break; // Limit suggestions dropdown to 8 items
            Label itemLabel = new Label(match);
            itemLabel.setStyle("-fx-padding: 4 8 4 8; -fx-cursor: hand;");
            CustomMenuItem menuItem = new CustomMenuItem(itemLabel, true);

            menuItem.setOnAction(e -> {
                setText(match);
                positionCaret(match.length());
                suggestionsPopup.hide();
            });

            suggestionsPopup.getItems().add(menuItem);
        }

        if (!suggestionsPopup.isShowing() && getScene() != null && getScene().getWindow() != null) {
            suggestionsPopup.show(this, Side.BOTTOM, 0, 0);
        }
    }
}
