package com.bar.timetable;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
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

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.util.ArrayList;
import java.util.List;

public class MyTimetableActivity extends AppCompatActivity
        implements FriendAdapter.OnFriendClickListener {

    private ImageButton btnAddClass;      // + 아이콘
    private ImageButton btnOpenMeeting;   // 사람들 아이콘

    private BottomSheetBehavior<View> bottomSheetBehavior;

    private EditText etSearchFriend;
    private RecyclerView rvFriends;
    private List<Friend> allFriends = new ArrayList<>();
    private FriendAdapter friendAdapter;

    // ✅ 내 시간표 테이블
    private TableLayout tableMyTimetable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_timetable);

        // 뷰들 가져오기
        btnAddClass = findViewById(R.id.btnAddClass);
        btnOpenMeeting = findViewById(R.id.btnOpenMeetingTime);
        tableMyTimetable = findViewById(R.id.tableTimetable);

        // 고정 바텀시트 뷰 & Behavior 가져오기
        View bottomSheet = findViewById(R.id.bottomSheet);
        bottomSheetBehavior = BottomSheetBehavior.from(bottomSheet);

        etSearchFriend = findViewById(R.id.etSearchFriend);
        rvFriends = findViewById(R.id.rvFriends);

        // 데이터 초기화
        initFriends();           // 친구 목록 세팅
        initMyTimetableGrid();   // 내 시간표 테이블 그리기
        initBottomSheetList();   // 바텀시트 친구 리스트

        // 시작할 때 살짝 보이는 상태(PEEK)로
        bottomSheetBehavior.setState(BottomSheetBehavior.STATE_COLLAPSED);

        // + 아이콘 누르면 AddClass(수업 추가) 화면으로 이동
        btnAddClass.setOnClickListener(v -> {
            Intent intent = new Intent(MyTimetableActivity.this, AddClassActivity.class);
            startActivity(intent);
        });

        // 사람들 아이콘 누르면 Meeting(미팅 가능 시간) 화면으로 이동
        btnOpenMeeting.setOnClickListener(v -> {
            Intent intent = new Intent(MyTimetableActivity.this, MeetingActivity.class);
            startActivity(intent);
        });
    }

    /** 샘플 친구 데이터 (MeetingActivity에서 쓰는 것과 동일하게) */
    private void initFriends() {
        allFriends.clear();
        allFriends.add(new Friend("홍길동"));
        allFriends.add(new Friend("홍길동2"));
        allFriends.add(new Friend("이길동"));
    }

    /** ✅ 내 시간표 테이블(요일 + 9~5시간) 그리기 */
    private void initMyTimetableGrid() {
        tableMyTimetable.removeAllViews();

        String[] days = {"", "월", "화", "수", "목", "금"};
        String[] times = {"9", "10", "11", "12", "1", "2", "3", "4", "5"};

        // 헤더 행 (요일)
        TableRow headerRow = new TableRow(this);
        for (String day : days) {
            TextView tv = createCell(day, true);
            headerRow.addView(tv);
        }
        tableMyTimetable.addView(headerRow);

        // 각 시간 행
        for (String time : times) {
            TableRow row = new TableRow(this);

            // 왼쪽 시간 칸
            TextView tvTime = createCell(time, true);
            row.addView(tvTime);

            // 월~금 빈 칸
            for (int i = 0; i < 5; i++) {
                TextView tvCell = createCell("", false);
                row.addView(tvCell);
            }

            tableMyTimetable.addView(row);
        }
    }

    /** 시간표 셀(TextView) 공통 생성 */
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

        // 시간표 칸 테두리 (이미 만들어둔 bg_timetable_cell 사용)
        tv.setBackgroundResource(R.drawable.bg_timetable_cell);
        return tv;
    }

    /** 바텀시트 안의 친구 리스트 초기화 */
    private void initBottomSheetList() {
        rvFriends.setLayoutManager(new LinearLayoutManager(this));

        // ★ 여기: STAR 모드로 생성
        friendAdapter = new FriendAdapter(
                allFriends,
                this,  // OnFriendClickListener 구현체 (MyTimetableActivity)
                FriendAdapter.VIEW_TYPE_STAR
        );
        rvFriends.setAdapter(friendAdapter);

        etSearchFriend.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start,
                                          int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start,
                                      int before, int count) {
                friendAdapter.filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }


    /** 사람 아이콘 눌렀을 때 바텀시트 상태 토글 */
    private void toggleBottomSheet() {
        if (bottomSheetBehavior.getState() == BottomSheetBehavior.STATE_EXPANDED) {
            bottomSheetBehavior.setState(BottomSheetBehavior.STATE_COLLAPSED);
        } else {
            bottomSheetBehavior.setState(BottomSheetBehavior.STATE_EXPANDED);
        }
    }

    /** 친구 한 명 클릭했을 때 (필요한 동작 넣기) */
    @Override
    public void onFriendClick(@NonNull Friend friend) {
        // 예시: 친구 선택하면 바텀시트만 접기
        bottomSheetBehavior.setState(BottomSheetBehavior.STATE_COLLAPSED);

        // TODO: 여기서 MeetingActivity로 넘기거나
        //      MyTimetable 화면에 "선택된 친구: ~" 표시하는 식으로 응용 가능
    }
}
