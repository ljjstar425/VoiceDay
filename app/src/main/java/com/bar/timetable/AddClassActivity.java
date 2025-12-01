package com.bar.timetable;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.NumberPicker;
import android.widget.TextView;
import android.widget.Button;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import android.view.LayoutInflater;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import org.w3c.dom.Text;

public class AddClassActivity extends AppCompatActivity {

    private ImageButton btnClose;
    private Button btnDone;
    private EditText etClassName, etProfessor;
    private LinearLayout layoutTimePlaceContainer;
    private TextView tvAddTimePlace;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_class);

        // 뷰 찾기
        btnClose = findViewById(R.id.btnClose);
        btnDone = findViewById(R.id.btnDone);
        etClassName = findViewById(R.id.etClassName);
        etProfessor = findViewById(R.id.etProfessor);
        layoutTimePlaceContainer = findViewById(R.id.layoutTimePlaceContainer);
        tvAddTimePlace = findViewById(R.id.tvAddTimePlace);

        // X 버튼 -> 화면 닫기
        btnClose.setOnClickListener(v -> finish());

        // '시간 및 장소 추가' 클릭 -> 시간/장소 블럭 하나 더 추가
        tvAddTimePlace.setOnClickListener(v -> {
            // item_time_place.xml을 inflate 해서 새로운 블럭 생성
            View newBlock = getLayoutInflater().inflate(
                    R.layout.item_time_place,
                    layoutTimePlaceContainer,
                    false
            );

            // 새 블럭 안의 요일/시간 텍스트에 클릭 리스너 설정
            setupTimePlaceBlock(newBlock);

            // 컨테이너에 추가
            layoutTimePlaceContainer.addView(newBlock);
        });

        // 완료 버튼 -> 현재는 첫 번째 블럭의 시간/장소만 결과로 넘김
        btnDone.setOnClickListener(v -> {
            String className = etClassName.getText().toString().trim();
            String professor = etProfessor.getText().toString().trim();

            String day = "";
            String time = "";
            String location = "";

            // 컨테이너 안에 최소 1개 블럭 있다고 가정 (includeFirstTimePlace)
            if (layoutTimePlaceContainer.getChildCount() > 0) {
                View first = layoutTimePlaceContainer.getChildAt(0);
                TextView tvDay = first.findViewById(R.id.tvDay);
                TextView tvTime = first.findViewById(R.id.tvTime);
                EditText etPlace = first.findViewById(R.id.etPlace);

                if (tvDay != null) {
                    day = tvDay.getText().toString().trim();
                }
                if (tvTime != null) {
                    time = tvTime.getText().toString().trim();
                }
                if (etPlace != null) {
                    location = etPlace.getText().toString().trim();
                }
            }

            Intent result = new Intent();
            result.putExtra("className", className);
            result.putExtra("professor", professor);
            result.putExtra("location", location);
            result.putExtra("day", day);
            result.putExtra("time", time);

            setResult(RESULT_OK, result);
            finish();
        });
    }

    /**
     * 시간/장소 블럭 하나에 대한 공통 설정
     */
    private void setupTimePlaceBlock(View block) {
        TextView tvDay = block.findViewById(R.id.tvDay);
        TextView tvTime = block.findViewById(R.id.tvTime);
        EditText etPlace = block.findViewById(R.id.etPlace);

        if (tvDay != null) {
            tvDay.setOnClickListener(v -> {
                // 요일 선택 바텀시트 열기
                showDayPickerBottomSheet(tvDay);
            });
        }

        if (tvTime != null) {
            tvTime.setOnClickListener(v -> {
                // 시간 선택 바텀시트 열기
                showTimePickerBottomSheet(tvTime);
            });
        }

        // etPlace는 지금은 별도 처리가 필요 없어서 그대로 둠
    }

    // 요일 선택 바텀시트
    private void showDayPickerBottomSheet(TextView targetTextView) {
        // 바텀시트 다이얼로그 생성
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View sheetView = LayoutInflater.from(this)
                .inflate(R.layout.bottom_sheet_day_picker, null);

        NumberPicker numberPickerDay = sheetView.findViewById(R.id.numberPickerDay);
        TextView tvCancel = sheetView.findViewById(R.id.tvCancel);
        TextView tvDone = sheetView.findViewById(R.id.tvDone);

        // 요일 목록
        String[] days = {"월요일", "화요일", "수요일", "목요일", "금요일", "토요일", "일요일"};

        numberPickerDay.setMinValue(0);
        numberPickerDay.setMaxValue(days.length - 1);
        numberPickerDay.setDisplayedValues(days);
        numberPickerDay.setWrapSelectorWheel(false);

        // 현재 TextView에 쓰여 있는 요일을 기본값으로 선택
        String current = targetTextView.getText().toString();
        int defaultIndex = 0;
        for (int i = 0; i < days.length; i++) {
            if (current.contains(days[i])) {   // "월요일 9:00 - 10:00" 같은 형식 대비
                defaultIndex = i;
                break;
            }
        }
        numberPickerDay.setValue(defaultIndex);

        // 취소
        tvCancel.setOnClickListener(v -> dialog.dismiss());

        // 완료
        tvDone.setOnClickListener(v -> {
            String selectedDay = days[numberPickerDay.getValue()];

            // 만약 "월요일 9:00 - 10:00" 형식이라면, 뒤 시간 부분은 유지하고 앞 요일만 교체
            String original = targetTextView.getText().toString();
            String resultText;

            if (original.contains(" ")) {
                // 첫 공백 이후는 그대로 사용
                int firstSpace = original.indexOf(" ");
                String tail = original.substring(firstSpace); // " 9:00 - 10:00"
                resultText = selectedDay + tail;
            } else {
                // 요일만 있는 경우
                resultText = selectedDay;
            }

            targetTextView.setText(resultText);
            dialog.dismiss();
        });

        dialog.setContentView(sheetView);
        dialog.show();
    }

    // 시간 선택 바텀시트
    private void showTimePickerBottomSheet(TextView targetTextView) {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View sheetView = LayoutInflater.from(this)
                .inflate(R.layout.bottom_sheet_time_picker, null);

        NumberPicker npStartAmPm = sheetView.findViewById(R.id.npStartAmPm);
        NumberPicker npStartHour = sheetView.findViewById(R.id.npStartHour);
        NumberPicker npStartMin  = sheetView.findViewById(R.id.npStartMin);
        NumberPicker npEndAmPm   = sheetView.findViewById(R.id.npEndAmPm);
        NumberPicker npEndHour   = sheetView.findViewById(R.id.npEndHour);
        NumberPicker npEndMin    = sheetView.findViewById(R.id.npEndMin);

        TextView tvCancel = sheetView.findViewById(R.id.tvTimeCancel);
        TextView tvDone   = sheetView.findViewById(R.id.tvTimeDone);

        // 오전/오후, 시, 분 데이터
        String[] ampm = {"오전", "오후"};

        String[] hours = new String[12];   // 1~12
        for (int i = 0; i < 12; i++) {
            hours[i] = String.valueOf(i + 1);
        }

        String[] minutes = new String[12]; // 00, 05, 10, ... , 55
        for (int i = 0; i < 12; i++) {
            minutes[i] = String.format("%02d", i * 5);
        }

        // NumberPicker 공통 설정 함수
        java.util.function.BiConsumer<NumberPicker, String[]> setupPicker =
                (picker, data) -> {
                    picker.setMinValue(0);
                    picker.setMaxValue(data.length - 1);
                    picker.setDisplayedValues(data);
                    picker.setWrapSelectorWheel(false);
                };

        setupPicker.accept(npStartAmPm, ampm);
        setupPicker.accept(npStartHour, hours);
        setupPicker.accept(npStartMin, minutes);
        setupPicker.accept(npEndAmPm, ampm);
        setupPicker.accept(npEndHour, hours);
        setupPicker.accept(npEndMin, minutes);

        // 현재 TextView에 적힌 시간에서 기본값 설정 ("9:00 - 10:00" 또는 "오전 9:00 - 오후 10:00" 등)
        String current = targetTextView.getText().toString();       // 예: "9:00 - 10:00"
        String[] rangeParts = current.split("-");
        String startStr = rangeParts.length > 0 ? rangeParts[0].trim() : "9:00";
        String endStr   = rangeParts.length > 1 ? rangeParts[1].trim() : "10:00";

        java.util.function.Consumer<String> applyStart = (time) -> {
            int ampmIdx = 0; // 기본 오전
            if (time.contains("오후")) ampmIdx = 1;
            time = time.replace("오전", "").replace("오후", "").trim(); // "9:00"

            String[] hm = time.split(":");
            int h = 9, m = 0;
            try {
                if (hm.length > 0) h = Integer.parseInt(hm[0].trim());
                if (hm.length > 1) m = Integer.parseInt(hm[1].trim());
            } catch (NumberFormatException ignored) {}

            // 24시 -> 12시 변환 (대충 맞춰주기)
            if (h == 0) {
                ampmIdx = 0;
                h = 12;
            } else if (h == 12) {
                ampmIdx = 1;
            } else if (h > 12) {
                ampmIdx = 1;
                h -= 12;
            }

            npStartAmPm.setValue(ampmIdx);
            npStartHour.setValue(Math.max(0, Math.min(11, h - 1)));
            npStartMin.setValue(Math.max(0, Math.min(11, m / 5)));
        };

        java.util.function.Consumer<String> applyEnd = (time) -> {
            int ampmIdx = 0;
            if (time.contains("오후")) ampmIdx = 1;
            time = time.replace("오전", "").replace("오후", "").trim();

            String[] hm = time.split(":");
            int h = 10, m = 0;
            try {
                if (hm.length > 0) h = Integer.parseInt(hm[0].trim());
                if (hm.length > 1) m = Integer.parseInt(hm[1].trim());
            } catch (NumberFormatException ignored) {}

            if (h == 0) {
                ampmIdx = 0;
                h = 12;
            } else if (h == 12) {
                ampmIdx = 1;
            } else if (h > 12) {
                ampmIdx = 1;
                h -= 12;
            }

            npEndAmPm.setValue(ampmIdx);
            npEndHour.setValue(Math.max(0, Math.min(11, h - 1)));
            npEndMin.setValue(Math.max(0, Math.min(11, m / 5)));
        };

        applyStart.accept(startStr);
        applyEnd.accept(endStr);

        // 취소
        tvCancel.setOnClickListener(v -> dialog.dismiss());

        // 완료
        tvDone.setOnClickListener(v -> {
            // 선택된 값 읽기
            String startAmPm = ampm[npStartAmPm.getValue()];
            String startHour = hours[npStartHour.getValue()];
            String startMin  = minutes[npStartMin.getValue()];

            String endAmPm   = ampm[npEndAmPm.getValue()];
            String endHour   = hours[npEndHour.getValue()];
            String endMin    = minutes[npEndMin.getValue()];

            // TextView에 표시할 형식: "오전 9:00 - 오전 10:00"
            String startText = startAmPm + " " + startHour + ":" + startMin;
            String endText   = endAmPm   + " " + endHour   + ":" + endMin;

            targetTextView.setText(startText + " - " + endText);
            dialog.dismiss();
        });

        dialog.setContentView(sheetView);
        dialog.show();
    }

}
