# 현재 프로젝트 상태 (STATE)

마지막 갱신: 2026-12-25 13:59 KST. 스냅샷이므로 매 세션 최신 HEAD/manifest를 다시 확인한다. 새 세션은 CLAUDE.md 0장부터 따르고, 이 "지금 상태"를 아래의 오래된 항목보다 우선한다.

## 지금 상태 (새 세션은 여기부터)

| 채널 | 버전 | 소스 | 공식 | Actions |
|---|---|---|---|---|
| Stable (main) | 3.0.235 | 604a94e | v2.7.0 | #235 |
| Prerelease (dev) | 3.0.237-dev.1 | 697b17c | v2.8.0-dev.5 | #237 (자동 빌드) |

- 양쪽 모두 코드는 V12.28(유리 스타일 균형/투명/틴트 구분, 색 살림). V12.29가 작업 브랜치에서 승인 대기 중.
- Manager에 보이는 우리 패치는 `Liquid Glass UI` 하나(V12.27에서 통합). 공식 `Liquid glass`는 다른 패치이며 dev.5부터 Manager 기본 선택.
- Prerelease는 MicroG 8(`app.morphe.android.gms`) 필요. 확인 시점에 시험판 8.0.0-dev.1만 있음. Stable은 MicroG 7.
- 자동 확인(`track-upstream.yml`)은 60분마다 스스로 이어지고 새 공식 버전을 자동 빌드함(#237로 확인). 추적 실행 1–2개가 waiting인 것은 정상. push 전에는 `build.yml` 실행만 확인.

**사용자 확인 대기 (실기기 미검증)**
1. V12.28: 비슷한 홈 화면에서 균형/투명/틴트 스크린샷 각 1장, 마음에 드는 스타일. 피드백에 따라 값 조정.
2. V12.27: 통합 패치 하나로 하단바·메뉴·Shorts 유리가 모두 나오는지.
3. 미해결: 미니플레이어를 X로 닫을 때 하단바가 번쩍임. 사용자 `LiquidGlassNavigation` logcat(BAR_DIAG) 필요. 원인 수정 후 임시 BAR_DIAG 제거.
4. V12.25.x: Shorts 좋아요 누를 때 원 유지, 스크롤 렉·배터리 체감.
5. V12.29(작업 브랜치, main/dev 승인 대기): Shorts 상단 원이 사라지거나 늦게 나오는 문제, 오른쪽 버튼 원이 없는 문제(RenderNext 버튼) 수정 + 임시 SHORTS_DIAG. 실기기 확인 후 SHORTS_DIAG 제거. 이미지 게시물의 RenderNext 버튼은 미확인.

## 배포 이력 (오래된 기록 포함)

- 내부 개발: V12.19.1(Shorts 상단 원 38dp) ← V12.19(Shorts 상단 검색·추가 작업 유리 원, 진단 제거) ← V12.18(메뉴 반사광 두 겹 + 임시 SHORTS_TOP_DIAG) ← V12.17(메뉴 채도+가장자리 색 분산, Menus V11.3) ← V12.16(Morphe Manager 변경 내역: Actions가 브랜치 루트 CHANGELOG.md 생성, liquid-glass/CHANGELOG.md + 공식 변경 내역) ← V12.15(하단바 누름 위치 하이라이트, YTXTube식 PLUS 흰 빛 8%+원형 15%, RadialGradient) ← V12.14.1(Shorts 영상 유리 설정 토글 "Shorts 영상 유리" 기본 켜짐·재시작 후 적용, 복사 10fps) ← V12.14(Shorts 원 PixelCopy 영상 굴절, VIDEO_DIAG 제거) ← V12.13.1(VIDEO_DIAG 창 전체) ← V12.13(하단바 누름 frosted→clear, 임시 VIDEO_DIAG) ← V12.12.8(진단 제거) ← V12.12.7(원을 자르는 컨테이너 최대 6단계 unclip) ← V12.12.6(LithoView 래퍼 FrameLayout unclip) ← V12.12.5(Litho 하위 클래스 unclip + clip 진단) ← V12.12.4(ripple 부모 unclip) ← V12.12.3(ripple mask 맞춤) ← V12.12.2 = V12.10(Shorts 화면 하단바 정적 유리 / Navigation V10.7, V10.6 휴식 위치 샘플링) + Shorts 이미지 게시물 유리 원(PostGlass, V12.11, 실기기 표시 확인) + 누름 ripple 맞춤 시도(RippleFit, V12.12–V12.12.2, 아직 ripple 못 찾음). RIPPLE_DIAG는 V12.12.8에서 제거됨. 일회성 상태 로그(v10.2/v10.3/v7.4/v10.6).
- (최신, 2026-12-22) Stable 3.0.218 / v2.7.0(재출시) / 소스 `e0c3f7b` (#218), Prerelease 3.0.217-dev.1 / v2.7.0 / 소스 `9d73934` (#217). V12.25.
- (이전) Stable 3.0.214 / 소스 `34f8597` (#214), Prerelease 3.0.215-dev.1 / 소스 `eba4b66`(코드는 `08142cb`와 동일, #215). 둘 다 공식 v2.7.0, V12.24.
- (이전) Stable 3.0.209 (v2.6.0) / 소스 `0104236`, Prerelease 3.0.210-dev.1 (v2.7.0-dev.15) / 소스 `7d1dfa4` (V12.23.1, Actions #209/#210 성공).
- (이전) Stable 3.0.206(v2.6.0) / 소스 `59e8117`, Prerelease 3.0.208-dev.1(v2.7.0-dev.15) / 소스 `ea9798a` (V12.23, Actions #206/#208 성공).
- (이전) Stable 3.0.204(v2.6.0) / 소스 `4cae125`, Prerelease 3.0.205-dev.1(v2.7.0-dev.14) / 소스 `8fac441` (V12.22.7, SURF_DIAG 제거, Actions #204/#205 성공).
- (이전) Stable 3.0.202(v2.6.0) / 소스 `0c57869`, Prerelease 3.0.203-dev.1(v2.7.0-dev.14) / 소스 `8ba1171` (V12.22.6, Actions #202/#203 성공).
- (이전) Stable 3.0.199(v2.6.0) / 소스 `e919160`, Prerelease 3.0.200-dev.1(v2.7.0-dev.10) / 소스 `f9ebaed` (V12.22.5 = V12.22.4 + 임시 SURF_DIAG, Actions #199/#200 성공).
- (이전) Stable 3.0.197(공식 v2.6.0) / 소스 `44f7057`, Prerelease 3.0.198-dev.1(공식 v2.7.0-dev.10) / 소스 `2c97e50` (V12.22.4 = 영상 뒤 하단바·렌즈 블러 14dp, Actions #197/#198 성공, Release·공개키 확인).
- (이전) Stable 3.0.153(v2.5.0) / 소스 `c94336e`, Prerelease 3.0.154-dev.1 / 소스 `de744e6` (V12.19.1). 이전 V12.19: 3.0.151 / 3.0.152-dev.1. 이전 V12.18.2: 3.0.149 / 3.0.150-dev.1. 이전 V12.18.1: 3.0.147 / 3.0.148-dev.1. 이전 V12.18: 3.0.145 / 3.0.146-dev.1. 이전 V12.17: Stable 3.0.143(v2.5.0) / 소스 `77d521d`, Prerelease 3.0.144-dev.1(공식 v2.6.0-dev.11) / 소스 `24cf717` (V12.17). 이전 V12.16: Stable 3.0.141(v2.5.0) / 소스 `5093315`, Prerelease 3.0.142-dev.1(공식 v2.6.0-dev.11) / 소스 `08a01da` (V12.16, Actions #141/#142 성공, Release draft=false·자산 7개, 공개키 동일, main/dev 차이 patches-bundle.json+CHANGELOG.md). 이전 V12.15: Stable 3.0.139(v2.5.0) / 소스 `42d6721`, Prerelease 3.0.140-dev.1(공식 v2.6.0-dev.11) / 소스 `3e1b704` (V12.15, Actions #139/#140 성공, Release draft=false·자산 7개, 공개키 동일). 이전 V12.14.1: Stable 3.0.137(v2.5.0) / 소스 `600e505`, Prerelease 3.0.138-dev.1(공식 v2.6.0-dev.10) / 소스 `a4a36b2` (V12.14.1, Actions #137/#138 성공, Release draft=false·자산 7개, 공개키 동일). 이전 V12.14: Stable 3.0.135(v2.5.0) / 소스 `ea99cf5`, Prerelease 3.0.136-dev.1(공식 v2.6.0-dev.10) / 소스 `45ea414` (V12.14). 이전 V12.13.1: 3.0.133 / 3.0.134-dev.1. 아래는 V12.12.2 기록.
- Stable 3.0.117, 공식 v2.5.0, 소스 커밋 `cdd18dd0648ba09b73ca39ccbbf1d2b8b9f3690b`, upstream `26846266c8c5f747507cddb92fc3965bb02e4d0c`.
- Prerelease 3.0.118-dev.1, 공식 v2.6.0-dev.9, 소스 커밋 `ee770c7b9921e3a83df91789e32a75d3d00efb49`, upstream `3cbceb6bf190a5ce0a562f0185d26e6fb19f385c`.
- 확인 근거: Actions #117/#118 성공, 양쪽 manifest·Release(draft=false, 자산 7개) 확인, 공개키 동일. APK 패치·실기기는 사용자 테스트 대기.

## 진행 중인 작업

- **V12.26 배포(Stable 3.0.228 / 소스 e2c181d / 공식 v2.7.0 / #228, Prerelease 3.0.229-dev.1 / 소스 2625d26 / 공식 v2.8.0-dev.3 / #229, 둘 다 성공, 자산 7개, 공개키 동일)**: 공식 2.8.0-dev.2/dev.3에서 자동 빌드 #227이 앵커 불일치로 실패했던 것을 해결. 새 구조 대응 + 공식 `Liquid glass` 패치와 겹침 방지 + 추적 cron 매시간. 컴파일 성공, 실기기 미검증. 매시간 cron은 11.5시간에 1회만 실행됨 → 추적을 자체 연쇄 방식(Environment `track-timer`, wait timer 60분)으로 변경, main/dev 반영(13fec0e / d230eb7), 타이머 생성·대기 진입 확인, 연쇄 동작 확인됨. 추적 실행 1개가 항상 waiting인 것이 정상. 최신 Prerelease 3.0.230-dev.1(소스 0b7dcbf, 공식 v2.8.0-dev.4, #230 성공, 실기기 미검증).
- **V12.25.4 배포(Stable 3.0.225 / 소스 179d6ff / 공식 v2.7.0 / #225, Prerelease 3.0.226-dev.1 / 소스 5514967 / 공식 v2.8.0-dev.1 / #226, 둘 다 성공, 자산 7개, 공개키 동일)**: Shorts 좋아요 누를 때 약 0.25초 유리 원이 사라지고 아이콘·ripple이 아래로 튀던 문제. 교체된 아이콘을 같은 프레임에 이어받음. 컴파일 성공, 실기기 미검증. 양쪽 기능 코드 동일(임시 BAR_DIAG 포함).
- **V12.25.3 + 임시 BAR_DIAG 배포(Stable 3.0.223 / 소스 a6aed34, #223 성공, 공식 v2.7.0; dev도 #226에서 동기화됨; 원인 확인 후 진단 제거)**: 미니플레이어 전환 후 빈 배경 캡처가 남아 유리가 사라지는 문제 수정, 스크롤 숨김 기준 32dp. 컴파일 성공, 실기기 미검증. **미해결**: 미니플레이어 닫을 때 바가 사라졌다 올라옴(원인 미확정, 사용자 BAR_DIAG 로그 대기).

- **배포 채널 결정(2026-12-22 사용자)**: 공식에 새 Prerelease가 없으면 Stable만 배포하고 dev는 소스만 동기화(CLAUDE.md 0장). dev manifest는 Stable 3.0.221을 가리킨다. 3.0.222-dev.1 Release·태그는 세션 권한(403)으로 못 지워 사용자가 직접 삭제해야 한다. 자동 추적(track-upstream.yml)도 공식 dev가 `-dev.N`일 때만 dev를 빌드한다. dev에 일반 push하면 build.yml은 여전히 배포하므로 소스 동기화에는 `[skip ci]`가 필요하다.

- **V12.25.2 배포(Stable 3.0.221 / 소스 355cba9, Prerelease 3.0.222-dev.1 / 소스 f10008a(사용자 삭제 예정), 공식 v2.7.0, Actions #221/#222 성공)**: Shorts 일시정지 중 영상 복사 중단, 바 버튼 측정을 레이아웃 변경 시/250ms로 축소. 실기기·성능 미검증. 보류: 빠른 스크롤 중 배경 재기록 축소(gfxinfo 결과 후).

- **V12.25.1 배포(Stable 3.0.219 / 소스 3485de3, Prerelease 3.0.220-dev.1 / 소스 c6560de, 공식 v2.7.0, Actions #219/#220 성공)**: 스크롤 숨김 애니메이션 비용 감소. 사용자 렉·배터리 체감 보고 후속, 수치 미측정. 확인 대기: 렉 변화, 숨김 시 아래 빈 띠 없음, `gfxinfo` 비교.

- **V12.25 배포(2026-12-22, 실기기 확인 대기: 사라짐/나타남, 숨은 자리 터치, 영상·Shorts·탭 전환 시 복귀, 다른 탭 누를 때 막 하나)**: 스크롤 숨김을 작아지며 사라지는 애니메이션으로 변경(V12.24의 작은 상태 제거).

- **V12.24 배포(2026-12-22, 실기기 확인 대기: 축소/복귀, 배경 정렬, 작은 상태 탭 누름, 다른 탭 누를 때 막 하나)**: 스크롤 시 하단바 84% 축소(숨김 대체, 설정 가능). 그리기 전용 `setAnimationMatrix` 사용, `setScaleX/Y`로 바꾸지 말 것(탭 판정 어긋남).

- **V12.23.1 배포(2026-12-22, 홈 꾹 누름 실기기 확인 대기)**: 선택 탭 누름 시 두 겹 막(공식 ButtonRipple 중복) 제거, 다크 누름 빛 60%.

- **V12.23 배포(2026-12-22, 실기기 밝기 배율 0.39·셰이더 정상 확인, 사용자 의견·꾹 누름 확인 대기)**: 참고 사진 3장 픽셀 실측에 맞춘 다크 하단바(균일 0.39배 어둡게, 선택 탭 흰 막 19%, 굴절 30dp, 검은 외곽선 제거).

- **V12.22.7 배포(2026-12-22)**: SURF_DIAG 제거만. logcat상 영상 surface가 바와 겹친 적 없음(meets=0), 감지 누락 없음 → V12.22.4 유지 제안. 홈 꾹 누름 외형 스크린샷 대기.

- **V12.22.6 배포(2026-12-22, 실기기 확인·logcat 대기, 이후 SURF_DIAG 제거)**: 누르는 동안 선택 렌즈 블러 최소 3dp + SURF_DIAG 오버플로 버그 수정. V12.22.5는 진단이 한 줄도 안 찍히는 버그가 있음. 아래 '감지 실패 추정'은 정정됨(녹화 속 카드는 정지 썸네일로 보임). V12.22.4 영상 감지는 미검증.

- **V12.22.5(2026-12-22 배포, 임시 SURF_DIAG)**: V12.22.4 녹화 확인 결과 미해결 — 누른 선택 렌즈에 블러 없는 선명한 내용(감지 실패 추정). SURF_DIAG(변화 시만, 20줄)로 영상 surface 위치 확인 중. 사용자 logcat 대기 → 원인 수정 후 SURF_DIAG 제거.

- **V12.22.4(2026-12-22 배포)**: 인라인 자동재생 영상이 바 뒤에 있으면(캡처가 영상 surface를 건너뛰어 정지 썸네일이 비치던 버그) 몸통·렌즈 블러 최소 14dp. 실기기 확인 대기(썸네일 형태 사라짐, 전환 거슬림, 스크롤 성능). RAW_DIAG는 V12.22.3에서 제거됨.

- **V12.22.1 배포(2026-12-21, Stable 3.0.191 / Prerelease 3.0.192-dev.1)**: 선택 렌즈가 블러 안 된 선명·고채도 원본을 보여 스티커처럼 보이던 버그 → pill tintStrength −0.3, frost 0.30, 쉴 때 블러 최소 3dp. 실기기 확인 대기(같은 썸네일 위 스크린샷). 수정 후에도 엉뚱한 위치 내용이면 pill 좌표 재조사.

- **V12.22 배포(2026-12-21, Stable 3.0.189 / Prerelease 3.0.190-dev.1)**: 참고 사진 재해석 — 회색 frosted가 아니라 어둡게 한 맑은 유리(다크 frost 0, dim 0.15, 블러 최소 3dp, outline 2dp·75%, pill 더 밝은 맑은 렌즈). **사용자 확정("괜찮네 이대로 마무리하자", 2026-12-21)** — 현재 값 유지. 선택적 추가 확인: 얼굴/진한 색 사진·어두운 배경 위 모습, 스크롤 성능.

- **V12.21.2 배포(2026-12-21, Stable 3.0.187 / Prerelease 3.0.188-dev.1)**: V12.21.1 회색(0.60)이 "애매"(탁한 플라스틱) → 중간 회색(frost 다크 0.48→0.27) + 위쪽 sheen. 실기기 확인 대기.

- **V12.21.1 배포(2026-12-21, Stable 3.0.185 / Prerelease 3.0.186-dev.1)**: 하단바 회색 더 중립·진하게(frost 다크 0.60→0.24, 회색 목표 혼합 0.8). V12.21 실기기: AGSL 정상(fallback 없음), 외형 참고 사진에 근접. 실기기 확인 대기: 새 회색 톤, 어두운 화면 스크린샷.

- **V12.21 배포(2026-12-21, Stable 3.0.183 / Prerelease 3.0.184-dev.1)**: 사용자 참고 사진식 하단바 — 회색 frosted 몸통(frost/frostLevel, Raw 블러 최소 5dp), 밝은 선택 렌즈(frost 0.42→0.58, edgeLight ≤0.85), 외곽 1.6dp 진한 테두리. 실기기 확인 대기: 외형·아이콘 가독성, logcat `Backdrop lens fallback` 없음(AGSL), 스크롤 부드러움.

- **V12.20 배포(2026-12-21, Stable 3.0.181 / Prerelease 3.0.182-dev.1)**: 앱 상단 툴바 유리 원 제거(사용자 요청, Shorts 원 유지), 하단바 가장자리 굴절 강화(refractionAmount 42dp×bend, ≤캡슐 높이). 실기기 확인 대기: 상단 원 사라짐, 하단바 밝은 배경 위 가장자리 효과·아이콘 가독성, You 탭 인라인 미리보기 음소거/CC 뒤 잘린 원 여부.

- **V12.19.2 배포(2026-12-21, Stable 3.0.179 / Prerelease 3.0.180-dev.1)**: 공식 v2.7.0-dev.10에서 dev 빌드 #164–#178 실패(anchor 불일치: Shorts 조회수 `isViewCountShown`, `createButtonCell`, `navigationBarTouched(View, MotionEvent)`) → apply.py 조건부 anchor(4번째 요소 표식)로 수정. v2.6.0 결과는 이전과 바이트 동일. 실기기 확인 대기: Prerelease Shorts 원·추가 버튼 원·조회수 칸(원 없음), 하단바 드래그/길게 누름. 위험: RenderNext 아이콘에서 원 중심 어긋남 가능(미검증). 조회수 칸 유리 원 여부 사용자 의견 대기.

- **번들 변경 없으면 배포 생략(완료, 2026-12-16)**: same_bundle.py + build.yml(force 입력, source_commit). #161/#162에서 새 Release·manifest 없이 끝남 확인. 최신 배포는 여전히 Stable 3.0.159 / Prerelease 3.0.160-dev.1.

- **Actions 저장 용량 정리 완료(2026-12-16)**: 기존 artifact 175개(약 6GB) 삭제, build.yml `retention-days: 1`(Actions #159/#160 성공, 새 artifact 1일 만료 확인). 최신: Stable 3.0.159(v2.6.0, 소스 `de396cb`), Prerelease 3.0.160-dev.1(v2.7.0-dev.3, 소스 `d88f9ff`). #156 dev 실패 원인 미확인. V12.19.1 실기기(38dp, Home 이중 원, 메뉴 반사광) 확인 대기.

- **V12.19.1 배포(Stable 3.0.153 / 소스 `c94336e`, Prerelease 3.0.154-dev.1 / 소스 `de744e6`, Actions #153/#154 성공)**: Shorts 상단 소리·검색·추가 작업 유리 원(V12.19, 실기기 표시 확인) 지름 38dp로 축소. 대기: 38dp 확인, Home 상단 이중 원·엉뚱한 원 없음, 메뉴 반사광(V11.4) 스크린샷.

- **V12.18.2 배포(Stable 3.0.149 / 소스 `22c829f`, Prerelease 3.0.150-dev.1 / 소스 `45c82a7`, Actions #149/#150 성공)**: V12.18(메뉴 반사광 두 겹, Menus V11.4, 실기기 셰이더 생성 확인·스크린샷 대기) + 임시 `SHORTS_TOP_DIAG`(V12.18 n=0, V12.18.1 분리 subtree라 0줄 → Activity decor 탐색으로 수정, 결론 후 제거). 다음: 사용자 logcat → Shorts 상단 버튼 유리 구현.

- **V12.17 배포 완료(Stable 3.0.143 / 소스 `77d521d`, Prerelease 3.0.144-dev.1 / 소스 `24cf717`, Actions #143/#144 성공, Release draft=false·자산 7개, 공개키 동일)**: 메뉴 채도 1.25 + 가장자리 색 분산(Menus V11.3). 실기기: logcat `V11.3 menu optics effect created`·fallback 경고 없음, 다크 스크린샷 글자 번짐 없음 확인. 사용자 "괜찮은데?"(2026-12-12) → 현재 값 유지로 완료. V12.16 Manager 변경 내역 실기기 정상, 다음 빌드 중복 없음 확인.

- **V12.15 실기기 확인됨("잘 되네", 2026-12-12)**. 세부 항목 참고: 다크 테마에서 탭 꾹 누름·선택 탭 드래그 → 하이라이트 세기, 손가락 추적, 떼면 깨끗이 사라지는지, 캡슐 밖 누출 없음. 밝은 테마는 약하게 보이는 게 의도. 피드백에 따라 세기 조정.

- **V12.14.1 실기기**: 발열·배터리 소모 체감 거의 없음(2026-12-12 사용자, 수치 아님), 스크린샷상 원 레이아웃 정상. 남은 확인: 굴절이 영상을 따라가는지(화면 녹화), 넘김 후 그라데이션이 오래 남는지(`paused; copy result=3` → 그렇다면 NO_DATA만 0.5–1초 재시도 검토), 이미지 게시물 꾹 누름. 토글은 하단바 Liquid Glass 설정 성능 패널.

- **누름 ripple 맞춤 완료(V12.12.7 실기기 사용자 확인 "괜찮은 듯", V12.12.8 배포)**. 남은 확인: 이미지 게시물 꾹 누름, 장시간 부작용.
- **V12.13 배포(3.0.131 / 3.0.132-dev.1, 소스 6111118 / 40b5a26, Actions #131/#132 성공)**: 하단바 선택 pill 평소 frosted→누르면 맑아짐·더 커짐 + 임시 VIDEO_DIAG(결정 후 제거). 실기기: 하단바 누름 효과 정상(스크린샷), VIDEO_DIAG는 4단계 안에서 영상 View 못 찾음(video=[]) → V12.13.1(창 전체 탐색, 2초 지연) 배포됨(3.0.133 / 3.0.134-dev.1, Actions #133/#134 성공), VIDEO_DIAG 결과: Shorts 영상은 ReelPlayerView 아래 SurfaceView. → V12.14(Shorts 원 PixelCopy 영상 굴절, 1/4·15fps·백그라운드, 절전/발열/실패 시 중지, VIDEO_DIAG 제거) 배포됨(3.0.135 / 3.0.136-dev.1, 소스 ea99cf5 / 45ea414, Actions #135/#136 성공). 실기기 로그: active(copy 138x678, bitmap 35x170, 셰이더 예외 없음), 30초 뒤 NO_DATA(3)로 5초 일시 중지 1회. 스크린샷·체감 확인 대기. 발열 체감 불분명 → V12.14.1(영상 유리 설정 토글 + 10fps) 배포됨(3.0.137 / 3.0.138-dev.1).
- **YTXTube 참고(사용자 ZIP, GPL-3.0)**: 하단바 누름 시 pill blur 해제+lens 증가, 터치 위치 방사형 하이라이트 등 차용 후보 — 사용자 선택 대기(2026-12-11 로그 참고).
- **이전 경과 V12.12.2 실기기(17:49)**: `RIPPLE_DIAG ... mount=[heb,hnu,RippleDrawable] ripple=mount` — 일반 영상 Shorts에서 ripple을 찾았고 스크린샷상 유리 원 안에 맞춰짐. 단, 꾹 누르면 일부분이 빔 → V12.12.3(ripple mask를 유리 원으로 교체) 배포됨(3.0.119 / 3.0.120-dev.1, 소스 a77222f / 2044993, Actions #119/#120 성공) — 실기기: ripple은 레이어 없음(swap=false), 원이 셀보다 6dp 위(circle=39,-18)라 부모 clipChildren에 잘림. V12.12.4(Litho 조상 unclip) 배포됨(3.0.121 / 3.0.122-dev.1, Actions #121/#122 성공) — 실기기: unclip=0, 스크린샷에서 윗부분 평평하게 잘림 확인. V12.12.5(ComponentHost 하위 클래스 포함, 4단계, `clip up=[...]` 진단) 배포됨(3.0.123 / 3.0.124-dev.1, Actions #123/#124 성공) — 실기기: hea(LithoView 계열) 해제됨(unclip=1)이나 위 FrameLayout(@-18, clip)이 여전히 자름. V12.12.6(단일 자식 래퍼 FrameLayout 해제) 배포됨(3.0.125 / 3.0.126-dev.1, Actions #125/#126 성공) — 실기기: 그 위 mcz(YouTube ViewGroup)도 같은 경계로 자름, 여전히 잘림. 사용자 1번 선택 → V12.12.7(원을 자르는 컨테이너 최대 6단계 해제) 배포됨(3.0.127 / 3.0.128-dev.1, Actions #127/#128 성공) — 실기기 unclip=5, 스크린샷상 잘림 선 없음(사용자 확인 대기). V12.12.8(RIPPLE_DIAG 제거) 작업 브랜치 준비, 배포 승인 대기. 그 뒤 게시물 확인 → RIPPLE_DIAG 제거.
- **이전 경과**: Shorts 버튼 길게 누름 시 YouTube 흰 원(누름 효과, 지름 약 47dp, 버튼 셀 중심 기준)이 유리 원(38dp, 아이콘 중심, 최대 7.5dp 리프트) 밖으로 나옴 — 영상·게시물 공통, 기존 동작. 사용자가 "ripple을 유리 원에 맞춤"(2번)을 선택.
  - 시도: V12.12 셀 bg/fg → `ripple=none`(bg=null fg=null). V12.12.1 자식·셀·부모 Litho 필드 깊이 2 → drawable 0개. V12.12.2(배포됨): 깊이 4, 조상 3단계, 실패 시 셀 필드 요약 진단.
  - 사용자에게 요청할 것: 3.0.117/3.0.118-dev.1 설치 → 앱 재시작 → 일반 Shorts·게시물 좋아요 길게 누름 스크린샷 + `logcat -d -v threadtime -s LiquidGlassNavigation`. `RIPPLE_DIAG ... ripple=mount|ancestorN`이면 성공 여부 스크린샷으로 확인, `none`이면 `up1..3=[...]`/`fields=[...]`로 흰 원 정체 판단.
  - 또 실패하면 사용자와 방향 재결정: (a) 흰 원 그대로 두고 RippleFit/RIPPLE_DIAG 전부 제거, (b) 유리 원을 흰 원 위치·크기에 맞춤(V12.9.3 레이아웃 변경이라 승인 필요), (c) 다른 탐색. 어떤 경우든 RIPPLE_DIAG는 결론 후 제거. 리플렉션 탐색은 실패 시 동작 변화 없음(안전 실패).
- 세션 기록 훅(`.claude/settings.json`, `session_guard.py`): 이전 세션 후반부터 UserPromptSubmit 동작 확인. 새 세션에서 SessionStart/Stop 동작 확인 필요.
- 미니플레이어 하단바 어두움 문제: V12.9.7로 해결(실기기 로그 reportedY=2340/restY=2160 + 스크린샷). 밝은 배경/스크롤/회전/다른 기기는 미검증, 보고 시 재조사.
- V12.10 실기기: Shorts 게시물·일반 영상 화면에서 정적 유리 캡슐 정상(위 45→중간 8→아래 25). 일반 영상 Shorts 유리 원 4개 정상(V12.9.8 회귀 없음). 이미지 게시물 원 미표시는 V12.11에서 수정, 실기기 스크린샷 1장으로 표시 확인. 남은 확인: ambient on/off, logcat DIAG 부재.
- Shorts 하단바: upstream STYLE_DARK_PLAYER(플레이어가 바 위에서 끝나 바는 검정)라 실제 굴절 불가. V10.7은 캡처/셰이더 없는 세로 그라데이션만 사용(배터리 영향 최소 목표, 미측정).
- Shorts V12.9.3 레이아웃 유지. 모든 레이아웃 및 재활용, 성능은 미검증.
- 향후 선택 과제: 메뉴 광학 표현, Shorts 상단 버튼, 회귀/성능 테스트. 사용자 요청 우선.

## 필수 보존 사항

V7.4 PivotBar 전체 clip, V10.2 빠른 움직임 최적화, V10.3 배경 재탐색 및 fallback, V10.5 stale redraw, V10.6 휴식 위치 샘플링, V11.2 맑은 메뉴, V11.2.1 커스텀 업데이트, Shorts 하트/38dp 목표 및 Litho 보정, 하나로 통합된 기본 선택 패치 `Liquid Glass UI`, 전체 공식 패치, 기존 signer 및 Manager manifest 자동 배포. 영상 SurfaceView/TextureView 캡처 금지(예외: 사용자 승인된 Shorts 영상 원 버튼 PixelCopy, CLAUDE.md 5장 조건).

자세한 규칙은 [CLAUDE.md](../CLAUDE.md), 이력은 [2026-12-10.md](2026-12-10.md), [2026-12-11.md](2026-12-11.md), [2026-12-12.md](2026-12-12.md), [2026-12-13.md](2026-12-13.md), [2026-12-16.md](2026-12-16.md), 테스트는 [TESTING.md](../liquid-glass/TESTING.md).
