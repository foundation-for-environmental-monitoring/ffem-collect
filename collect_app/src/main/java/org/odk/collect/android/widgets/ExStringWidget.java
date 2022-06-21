/*
 * Copyright (C) 2012 University of Washington
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except
 * in compliance with the License. You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under the License
 * is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express
 * or implied. See the License for the specific language governing permissions and limitations under
 * the License.
 */

package org.odk.collect.android.widgets;

import static org.odk.collect.android.formentry.questions.WidgetViewUtils.createSimpleButton;
import static org.odk.collect.android.injection.DaggerUtils.getComponent;
import static org.odk.collect.android.utilities.ApplicationConstants.RequestCodes;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.text.Editable;
import android.text.Selection;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.net.Uri;
import android.text.Html;
import android.widget.TextView;
import android.util.TypedValue;
import android.view.View;

import org.javarosa.core.model.data.StringData;
import org.odk.collect.android.R;
import org.odk.collect.android.externaldata.ExternalAppsUtils;
import org.odk.collect.android.formentry.questions.QuestionDetails;
import org.odk.collect.android.formentry.questions.WidgetViewUtils;
import org.odk.collect.android.widgets.interfaces.ButtonClickListener;
import org.odk.collect.android.widgets.interfaces.WidgetDataReceiver;
import org.odk.collect.android.widgets.utilities.StringRequester;
import org.odk.collect.android.widgets.utilities.WaitingForDataRegistry;
import org.odk.collect.android.utilities.Appearances;

import java.io.Serializable;

import timber.log.Timber;

import static android.content.Intent.ACTION_SENDTO;
import static android.content.DialogInterface.BUTTON_NEGATIVE;
import static android.content.DialogInterface.BUTTON_POSITIVE;
import static io.ffem.collect.android.helper.AppHelper.getUnitText;
import static org.odk.collect.android.formentry.questions.WidgetViewUtils.createRedoButton;
import static org.odk.collect.android.formentry.questions.WidgetViewUtils.createSimpleButton;
import static org.odk.collect.android.injection.DaggerUtils.getComponent;
import static org.odk.collect.android.utilities.ApplicationConstants.RequestCodes;

/**
 * <p>Launch an external app to supply a string value. If the app
 * does not launch, enable the text area for regular data entry.</p>
 * <p>
 * <p>The default button text is "Launch"
 * <p>
 * <p>You may override the button text and the error text that is
 * displayed when the app is missing by using jr:itext() values.
 * <p>
 * <p>To use this widget, define an appearance on the &lt;input/&gt;
 * tag that begins "ex:" and then contains the intent action to lauch.
 * <p>
 * <p>e.g.,
 * <p>
 * <pre>
 * &lt;input appearance="ex:change.uw.android.TEXTANSWER" ref="/form/passPhrase" &gt;
 * </pre>
 * <p>or, to customize the button text and error strings with itext:
 * <pre>
 *      ...
 *      &lt;bind nodeset="/form/passPhrase" type="string" /&gt;
 *      ...
 *      &lt;itext&gt;
 *        &lt;translation lang="English"&gt;
 *          &lt;text id="textAnswer"&gt;
 *            &lt;value form="short"&gt;Text question&lt;/value&gt;
 *            &lt;value form="long"&gt;Enter your pass phrase&lt;/value&gt;
 *            &lt;value form="buttonText"&gt;Get Pass Phrase&lt;/value&gt;
 *            &lt;value form="noAppErrorString"&gt;Pass Phrase Tool is not installed!
 *             Please proceed to manually enter pass phrase.&lt;/value&gt;
 *          &lt;/text&gt;
 *        &lt;/translation&gt;
 *      &lt;/itext&gt;
 *    ...
 *    &lt;input appearance="ex:change.uw.android.TEXTANSWER" ref="/form/passPhrase"&gt;
 *      &lt;label ref="jr:itext('textAnswer')"/&gt;
 *    &lt;/input&gt;
 * </pre>
 */
@SuppressLint("ViewConstructor")
public class ExStringWidget extends StringWidget implements WidgetDataReceiver, ButtonClickListener {
    private final WaitingForDataRegistry waitingForDataRegistry;

    private boolean hasExApp = true;
    private final StringRequester stringRequester;
    public View launchIntentButton;
    public TextView unitText;

    public ExStringWidget(Context context, QuestionDetails questionDetails, WaitingForDataRegistry waitingForDataRegistry, StringRequester stringRequester) {
        super(context, questionDetails);
        this.waitingForDataRegistry = waitingForDataRegistry;
        this.stringRequester = stringRequester;
        getComponent(context).inject(this);
    }

    @Override
    protected void setUpLayout(Context context) {
        answerText.setText(getFormEntryPrompt().getAnswerText());
        if (getFormEntryPrompt().getAnswerText() == null) {
            launchIntentButton = createSimpleButton(getContext(), getFormEntryPrompt().isReadOnly(), getButtonText(), getAnswerFontSize(), this);
        } else {
            launchIntentButton = createRedoButton(getContext(), getFormEntryPrompt().isReadOnly(), getAnswerFontSize(), this);
        }
        LinearLayout answerLayout = new LinearLayout(getContext());
        answerLayout.setOrientation(LinearLayout.VERTICAL);
        LinearLayout resultLayout = new LinearLayout(getContext());
        resultLayout.setOrientation(LinearLayout.HORIZONTAL);

        // Brand change - Display answer above the button
        unitText = new TextView(context);
        unitText.setTextSize(TypedValue.COMPLEX_UNIT_DIP, getAnswerFontSize());
        if (Appearances.hasAppearance(getFormEntryPrompt(), Appearances.EX)) {
            if (getFormEntryPrompt().getAnswerText() != null) {
                resultLayout.addView(answerText);
                unitText.setText(getUnitText(getFormEntryPrompt().getQuestion().getAppearanceAttr(), "",""));
                resultLayout.addView(unitText);
                answerLayout.addView(resultLayout);
                resultLayout.addView(launchIntentButton);
            } else {
                answerLayout.addView(launchIntentButton);
            }
        } else {
            resultLayout.addView(answerText);
            answerLayout.addView(resultLayout);
        }

        addAnswerView(answerLayout, WidgetViewUtils.getStandardMargin(context));
    }

    private String getButtonText() {
        String v = getFormEntryPrompt().getSpecialFormQuestionText("buttonText");
        // Brand change
        String question = getFormEntryPrompt().getLongText();
        if (question == null) {
            question = "";
        }
        if (question.length() > 25) {
            question = question.substring(0, 25) + "…";
        }
        return v != null ? v : question ;
    }

    protected Serializable getAnswerForIntent() {
        return getFormEntryPrompt().getAnswerText();
    }

    protected int getRequestCode() {
        return RequestCodes.EX_STRING_CAPTURE;
    }

    @Override
    public void setData(Object answer) {
        StringData stringData = ExternalAppsUtils.asStringData(answer);
        answerText.setText(stringData == null ? null : stringData.getValue().toString());
        // Brand change
        if (stringData != null && unitText != null) {
            unitText.setText(getUnitText(getFormEntryPrompt().getQuestion().getAppearanceAttr(), "",""));
        }
        widgetValueChanged();
    }

    @Override
    public void setFocus(Context context) {
        if (hasExApp) {
            softKeyboardController.hideSoftKeyboard(answerText);
            // focus on launch button
            launchIntentButton.requestFocus();
        } else {
            if (!getFormEntryPrompt().isReadOnly()) {
                // Brand change ------
//                softKeyboardController.showSoftKeyboard(answerText);
            /*
             * If you do a multi-question screen after a "add another group" dialog, this won't
             * automatically pop up. It's an Android issue.
             *
             * That is, if I have an edit text in an activity, and pop a dialog, and in that
             * dialog's button's OnClick() I call edittext.requestFocus() and
             * showSoftInput(edittext, 0), showSoftinput() returns false. However, if the
             * edittext
             * is focused before the dialog pops up, everything works fine. great.
             */
            } else {
                softKeyboardController.hideSoftKeyboard(answerText);
            }
        }
    }

    @Override
    public void setOnLongClickListener(OnLongClickListener l) {
        answerText.setOnLongClickListener(l);
        launchIntentButton.setOnLongClickListener(l);
    }

    @Override
    public void cancelLongPress() {
        super.cancelLongPress();
        answerText.cancelLongPress();
        launchIntentButton.cancelLongPress();
    }

    @Override
    public void onButtonClick(int buttonId) {
        waitingForDataRegistry.waitForData(getFormEntryPrompt().getIndex());
        stringRequester.launch((Activity) getContext(), getRequestCode(), getFormEntryPrompt(), getAnswerForIntent(), (String errorMsg) -> {
            onException(errorMsg);
            return null;
        });
        // Brand change
        if (answerText.getText().toString().isEmpty()) {
            waitingForDataRegistry.waitForData(getFormEntryPrompt().getIndex());
            try {
                Intent intent = new ExternalAppIntentProvider().getIntentToRunExternalApp(getContext(), getFormEntryPrompt(), activityAvailability, Collect.getInstance().getPackageManager());
                // ACTION_SENDTO used for sending text messages or emails doesn't require any results
                if (ACTION_SENDTO.equals(intent.getAction())) {
                    getContext().startActivity(intent);
                } else {
                    fireActivity(intent);
                }
            } catch (Exception | Error e) {
                onException(e.getMessage());
            }
        } else {
            AlertDialog alertDialog = new AlertDialog.Builder(getContext(), R.style.AlertDialogTheme).create();
            alertDialog.setTitle(getContext().getString(R.string.delete_and_redo));

            String question = getFormEntryPrompt().getLongText();
            if (question == null) {
                question = "";
            }
            if (question.length() > 50) {
                question = question.substring(0, 50) + "...";
            }

            alertDialog.setMessage(getContext().getString(R.string.confirm_redo,
                    question) + "\n\n" + getContext().getString(R.string.result_will_be_erased));

            DialogInterface.OnClickListener quitListener = (dialog, button) -> {
                if (button == BUTTON_POSITIVE) { // yes
                    waitingForDataRegistry.waitForData(getFormEntryPrompt().getIndex());
                    try {
                        Intent intent = new ExternalAppIntentProvider().getIntentToRunExternalApp(getContext(), getFormEntryPrompt(), activityAvailability, Collect.getInstance().getPackageManager());
                        // ACTION_SENDTO used for sending text messages or emails doesn't require any results
                        if (ACTION_SENDTO.equals(intent.getAction())) {
                            getContext().startActivity(intent);
                        } else {
                            fireActivity(intent);
                        }
                    } catch (Exception | Error e) {
                        onException(e.getMessage());
                    }
                }
            };
            alertDialog.setCancelable(true);
            alertDialog
                    .setButton(BUTTON_POSITIVE, getContext().getString(R.string.redo_test), quitListener);
            alertDialog.setButton(BUTTON_NEGATIVE, getContext().getString(R.string.clear_answer_no),
                    quitListener);
            alertDialog.show();
        }
    }

    private void focusAnswer() {
        // Brand change ------
//        softKeyboardController.showSoftKeyboard(answerText);
    }

// Brand change -----------
//    private void onException(String toastText) {
//        hasExApp = false;
//        if (!getFormEntryPrompt().isReadOnly()) {
//            answerText.setBackground((new EditText(getContext())).getBackground());
//            answerText.setFocusable(true);
//            answerText.setFocusableInTouchMode(true);
//            answerText.setEnabled(true);
//            answerText.addTextChangedListener(new TextWatcher() {
//                @Override
//                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
//                }
//
//                @Override
//                public void onTextChanged(CharSequence s, int start, int before, int count) {
//                }
//
//                @Override
//                public void afterTextChanged(Editable s) {
//                    widgetValueChanged();
//                }
//            });
//        }
//        launchIntentButton.setEnabled(false);
//        launchIntentButton.setFocusable(false);
//        waitingForDataRegistry.cancelWaitingForData();
//
//        Toast.makeText(getContext(),
//                toastText, Toast.LENGTH_SHORT)
//                .show();
//        Timber.d(toastText);
//        focusAnswer();
//        Selection.setSelection(answerText.getText(), answerText.getText().toString().length());
//    }

    // Brand change -----------
    private void onException(String toastText) {
        hasExApp = false;
        // Brand change
        String exSpec = getFormEntryPrompt().getAppearanceHint().replaceFirst("^ex[:]", "");
        final String intentName = ExternalAppsUtils.extractIntentName(exSpec);
        if (intentName.startsWith("io.ffem")) {
            String appName =  intentName.substring(intentName.indexOf("ffem"));
            appName = appName.substring(appName.indexOf("ffem"), appName.indexOf(".")) +
                    " " + Character.toUpperCase(appName.charAt(appName.indexOf(".") + 1)) +
                    appName.substring(appName.indexOf(".") + 2);

            AlertDialog.Builder builder = new AlertDialog.Builder(getContext(), R.style.Theme_AppCompat_Light_Dialog);
            builder.setTitle(R.string.app_not_found)
                    .setMessage(Html.fromHtml(getContext().getString(R.string.install_app, appName)))
                    .setPositiveButton(R.string.go_to_play_store, (dialogInterface, i)
                            -> getContext().startActivity(new Intent(Intent.ACTION_VIEW,
                            Uri.parse("https://play.google.com/store/apps/developer?id=Foundation+for+Environmental+Monitoring"))))
                    .setNegativeButton(android.R.string.cancel,
                            (dialogInterface, i) -> dialogInterface.dismiss())
                    .setCancelable(false)
                    .show();
        } else {
            Toast.makeText(getContext(), toastText, Toast.LENGTH_SHORT).show();
            Timber.d(toastText);
        }
        focusAnswer();
        Selection.setSelection(answerText.getText(), answerText.getText().toString().length());
    }
}
