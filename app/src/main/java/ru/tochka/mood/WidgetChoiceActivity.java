package ru.tochka.mood;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.Toast;
import java.util.List;
import java.util.function.Consumer;

public final class WidgetChoiceActivity extends Activity {
  private AlertDialog dialog;

  @Override
  protected void onCreate(Bundle state) {
    super.onCreate(state);
    int slot = getIntent().getIntExtra("slot", -1);
    int widget = getIntent().getIntExtra("widget", -1);
    if (slot < 0 || slot > 8 || widget < 0) {
      finish();
      return;
    }
    try (MoodStore store = new MoodStore(this)) {
      Emotion parent = store.slots().get(slot);
      List<Emotion> choices = store.variants(parent.key);
      if (!parent.key.equals(getIntent().getStringExtra("parent")) || choices.isEmpty()) {
        MoodWidget.refreshAll(this);
        finish();
        return;
      }
      dialog =
          choose(
              this,
              parent,
              choices,
              selected ->
                  sendBroadcast(MoodWidget.recordIntent(this, widget, slot, selected.key, true)));
      dialog.setOnDismissListener(ignored -> finish());
    } catch (RuntimeException ex) {
      Toast.makeText(this, "Не удалось открыть варианты", Toast.LENGTH_LONG).show();
      finish();
    }
  }

  static AlertDialog choose(
      Activity activity, Emotion parent, List<Emotion> choices, Consumer<Emotion> onChoice) {
    String[] labels = choices.stream().map(e -> e.title).toArray(String[]::new);
    return new AlertDialog.Builder(activity)
        .setTitle(parent.title)
        .setItems(labels, (dialog, index) -> onChoice.accept(choices.get(index)))
        .setNegativeButton("Отмена", null)
        .show();
  }

  @Override
  protected void onDestroy() {
    if (dialog != null) {
      dialog.setOnDismissListener(null);
      dialog.dismiss();
    }
    super.onDestroy();
  }
}
