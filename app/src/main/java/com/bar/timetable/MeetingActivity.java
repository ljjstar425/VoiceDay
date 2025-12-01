package com.bar.timetable;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;

public class MeetingActivity extends AppCompatActivity
        implements FriendAdapter.OnFriendClickListener {

    private ChipGroup chipGroupFriends;
    private TableLayout tableTimetable;
    private ImageButton btnBack;
    private ImageButton btnOpenFriendSheet;

    private List<Friend> allFriends = new ArrayList<>();
    private FriendAdapter friendAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_meeting);

        chipGroupFriends = findViewById(R.id.chipGroupFriends);
        tableTimetable = findViewById(R.id.tableTimetable);
        btnBack = findViewById(R.id.btnBack);

        initFriends();
        initFriendChips();
        initTimetableGrid();

        btnBack.setOnClickListener(v -> finish());
    }

    /** 샘플 친구 데이터 */
    private void initFriends() {
        allFriends.add(new Friend("홍길동"));
        allFriends.add(new Friend("홍길동2"));
        allFriends.add(new Friend("이길동"));

        // 처음엔 첫 번째 친구 선택 상태로
        if (!allFriends.isEmpty()) {
            allFriends.get(0).setSelected(true);
        }
    }

    /** 상단 ChipGroup에 Chip 추가 */
    private void initFriendChips() {
        chipGroupFriends.removeAllViews();

        for (Friend friend : allFriends) {
            Chip chip = (Chip) LayoutInflater.from(this)
                    .inflate(R.layout.item_friend_chip, chipGroupFriends, false);
            chip.setText(friend.getName());
            chip.setCheckable(true);
            chip.setChecked(friend.isSelected());

            chip.setOnClickListener(v -> {
                for (Friend f : allFriends) {
                    f.setSelected(f.getName().equals(friend.getName()));
                }
                // ChipGroup 전체 다시 표시
                initFriendChips();
                // TODO: 선택된 친구에 맞게 시간표 데이터 변경이 필요하면 여기서 처리
            });

            chipGroupFriends.addView(chip);
        }
    }

    /** 시간표 TableLayout(요일 + 9~17시) 그리기 */
    private void initTimetableGrid() {
        tableTimetable.removeAllViews();

        String[] days = {"", "월", "화", "수", "목", "금"};
        String[] times = {"9", "10", "11", "12", "1", "2", "3", "4", "5"};

        // 헤더 행 (요일)
        TableRow headerRow = new TableRow(this);
        for (String day : days) {
            TextView tv = createCell(day, true);
            headerRow.addView(tv);
        }
        tableTimetable.addView(headerRow);

        // 시간 행
        for (String time : times) {
            TableRow row = new TableRow(this);

            // 왼쪽 시간 칸
            TextView tvTime = createCell(time, true);
            row.addView(tvTime);

            // 월~금 빈 칸
            for (int i = 0; i < 5; i++) {
                TextView tvCell = createCell("", false);
                // 클릭하면 나중에 회색 블록 넣는 등 활용 가능
                row.addView(tvCell);
            }

            tableTimetable.addView(row);
        }
    }

    /** 셀(TextView) 생성 헬퍼 */
    private TextView createCell(String text, boolean isHeader) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setPadding(16, 16, 16, 16);
        tv.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);

        TableRow.LayoutParams params =
                new TableRow.LayoutParams(0,
                        TableRow.LayoutParams.WRAP_CONTENT, 1f);
        tv.setLayoutParams(params);

        if (isHeader) {
            tv.setTextSize(14);
            tv.setTypeface(tv.getTypeface(), android.graphics.Typeface.BOLD);
        } else {
            tv.setTextSize(13);
        }

        tv.setBackgroundResource(R.drawable.bg_timetable_cell); // 테두리 모양
        return tv;
    }

    /** 친구 선택 바텀시트 띄우기 */
    private void showFriendBottomSheet() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);

        View view = getLayoutInflater()
                .inflate(R.layout.bottom_sheet_friends, null, false);
        dialog.setContentView(view);

        EditText etSearch = view.findViewById(R.id.etSearchFriend);
        RecyclerView rvFriends = view.findViewById(R.id.rvFriends);

        rvFriends.setLayoutManager(new LinearLayoutManager(this));

        // ★ 여기: RADIO 모드로 생성
        friendAdapter = new FriendAdapter(
                allFriends,
                this,  // OnFriendClickListener 구현체 (MeetingActivity)
                FriendAdapter.VIEW_TYPE_RADIO
        );
        rvFriends.setAdapter(friendAdapter);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                friendAdapter.filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        dialog.show();
    }

    /** 바텀시트에서 친구 눌렀을 때 */
    @Override
    public void onFriendClick(@NonNull Friend friend) {
        // 선택 상태 업데이트
        for (Friend f : allFriends) {
            f.setSelected(f.getName().equals(friend.getName()));
        }
        // 상단 Chip 다시 그림
        initFriendChips();
        // TODO: 시간표 데이터도 친구에 맞게 바꾸려면 여기서 갱신

        // 바텀시트는 어댑터에서 dismiss 대신,
        // 여기에서는 그냥 Toast만 띄우거나 실제로는
        // dialog를 멤버 변수로 두고 닫을 수 있음.
    }
}
