package me.lotiny.misty.utils;

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.action.DialogActionCallback;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import io.papermc.paper.registry.data.dialog.input.NumberRangeDialogInput;
import io.papermc.paper.registry.data.dialog.input.SingleOptionDialogInput;
import io.papermc.paper.registry.data.dialog.input.TextDialogInput;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import lombok.experimental.UtilityClass;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickCallback;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

@UtilityClass
public class DialogUtils {

    private static final String INPUT_KEY = "input";
    private static final ClickCallback.Options ONE_USE =
            ClickCallback.Options.builder().uses(1).build();

    public TextInputBuilder textInput(String title, String label) {
        return new TextInputBuilder(title, label);
    }

    public SliderBuilder slider(String title, String label, float min, float max) {
        return new SliderBuilder(title, label, min, max);
    }

    public SingleOptionBuilder singleOption(String title, String label) {
        return new SingleOptionBuilder(title, label);
    }

    private Dialog buildConfirmation(
            String title,
            DialogInput input,
            String confirmLabel,
            DialogActionCallback confirmCallback,
            String cancelLabel,
            Runnable onCancel) {
        ActionButton.Builder confirm = ActionButton.builder(Component.text(confirmLabel, NamedTextColor.GREEN));
        if (confirmCallback != null) {
            confirm.action(DialogAction.customClick(confirmCallback, ONE_USE));
        }

        ActionButton.Builder cancel = ActionButton.builder(Component.text(cancelLabel, NamedTextColor.RED));
        if (onCancel != null) {
            cancel.action(DialogAction.customClick((view, audience) -> onCancel.run(), ONE_USE));
        }

        return Dialog.create(builder -> builder.empty()
                .base(DialogBase.builder(Component.text(title))
                        .inputs(List.of(input))
                        .build())
                .type(DialogType.confirmation(confirm.build(), cancel.build())));
    }

    public static final class TextInputBuilder {

        private final String title;
        private final String label;
        private String initial = "";
        private int maxLength = -1;
        private String confirmLabel = "Confirm";
        private String cancelLabel = "Cancel";
        private Consumer<String> onConfirm;
        private Runnable onCancel;

        private TextInputBuilder(String title, String label) {
            this.title = title;
            this.label = label;
        }

        public TextInputBuilder initial(String initial) {
            this.initial = Objects.requireNonNullElse(initial, "");
            return this;
        }

        public TextInputBuilder maxLength(int maxLength) {
            this.maxLength = maxLength;
            return this;
        }

        public TextInputBuilder confirmLabel(String confirmLabel) {
            this.confirmLabel = confirmLabel;
            return this;
        }

        public TextInputBuilder cancelLabel(String cancelLabel) {
            this.cancelLabel = cancelLabel;
            return this;
        }

        public TextInputBuilder onConfirm(Consumer<String> onConfirm) {
            this.onConfirm = onConfirm;
            return this;
        }

        public TextInputBuilder onCancel(Runnable onCancel) {
            this.onCancel = onCancel;
            return this;
        }

        public Dialog build() {
            TextDialogInput.Builder input =
                    DialogInput.text(INPUT_KEY, Component.text(label)).initial(initial);
            if (maxLength > 0) {
                input.maxLength(maxLength);
            }

            DialogActionCallback confirmCallback =
                    onConfirm != null ? (view, audience) -> onConfirm.accept(view.getText(INPUT_KEY)) : null;

            return buildConfirmation(title, input.build(), confirmLabel, confirmCallback, cancelLabel, onCancel);
        }

        public void open(Player player) {
            player.closeInventory();
            player.showDialog(build());
        }
    }

    public static final class SliderBuilder {

        private final String title;
        private final String label;
        private final float min;
        private final float max;
        private Float initial;
        private Float step = 1f;
        private String confirmLabel = "Confirm";
        private String cancelLabel = "Cancel";
        private Consumer<Float> onConfirm;
        private Runnable onCancel;

        private SliderBuilder(String title, String label, float min, float max) {
            this.title = title;
            this.label = label;
            this.min = min;
            this.max = max;
        }

        public SliderBuilder initial(float initial) {
            this.initial = Math.clamp(initial, min, max);
            return this;
        }

        public SliderBuilder step(float step) {
            this.step = step;
            return this;
        }

        public SliderBuilder confirmLabel(String confirmLabel) {
            this.confirmLabel = confirmLabel;
            return this;
        }

        public SliderBuilder cancelLabel(String cancelLabel) {
            this.cancelLabel = cancelLabel;
            return this;
        }

        public SliderBuilder onConfirm(Consumer<Float> onConfirm) {
            this.onConfirm = onConfirm;
            return this;
        }

        public SliderBuilder onCancel(Runnable onCancel) {
            this.onCancel = onCancel;
            return this;
        }

        public Dialog build() {
            NumberRangeDialogInput.Builder input = DialogInput.numberRange(INPUT_KEY, Component.text(label), min, max);
            if (initial != null) {
                input.initial(initial);
            }
            if (step != null && step > 0) {
                input.step(step);
            }

            DialogActionCallback confirmCallback = onConfirm != null
                    ? (view, audience) -> {
                        Float value = view.getFloat(INPUT_KEY);
                        if (value != null) {
                            onConfirm.accept(value);
                        }
                    }
                    : null;

            return buildConfirmation(title, input.build(), confirmLabel, confirmCallback, cancelLabel, onCancel);
        }

        public void open(Player player) {
            player.closeInventory();
            player.showDialog(build());
        }
    }

    public static final class SingleOptionBuilder {

        private final String title;
        private final String label;
        private final List<SingleOptionDialogInput.OptionEntry> options = new ArrayList<>();
        private boolean hasInitial;
        private String confirmLabel = "Confirm";
        private String cancelLabel = "Cancel";
        private Consumer<String> onConfirm;
        private Runnable onCancel;

        private SingleOptionBuilder(String title, String label) {
            this.title = title;
            this.label = label;
        }

        public SingleOptionBuilder option(String id, String display, boolean initial) {
            boolean selected = initial && !hasInitial;
            if (selected) {
                hasInitial = true;
            }
            options.add(SingleOptionDialogInput.OptionEntry.create(id, Component.text(display), selected));
            return this;
        }

        public SingleOptionBuilder confirmLabel(String confirmLabel) {
            this.confirmLabel = confirmLabel;
            return this;
        }

        public SingleOptionBuilder cancelLabel(String cancelLabel) {
            this.cancelLabel = cancelLabel;
            return this;
        }

        public SingleOptionBuilder onConfirm(Consumer<String> onConfirm) {
            this.onConfirm = onConfirm;
            return this;
        }

        public SingleOptionBuilder onCancel(Runnable onCancel) {
            this.onCancel = onCancel;
            return this;
        }

        public Dialog build() {
            SingleOptionDialogInput input = DialogInput.singleOption(INPUT_KEY, Component.text(label), options)
                    .build();

            DialogActionCallback confirmCallback = onConfirm != null
                    ? (view, audience) -> {
                        String value = view.getText(INPUT_KEY);
                        if (value != null) {
                            onConfirm.accept(value);
                        }
                    }
                    : null;

            return buildConfirmation(title, input, confirmLabel, confirmCallback, cancelLabel, onCancel);
        }

        public void open(Player player) {
            player.closeInventory();
            player.showDialog(build());
        }
    }
}
