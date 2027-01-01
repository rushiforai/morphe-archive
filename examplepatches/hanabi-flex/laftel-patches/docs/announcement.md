# 공지 올리기

`Patch settings` 패치가 들어간 앱은 시작할 때 `main` 브랜치의 `ANNOUNCEMENT.md`를 읽어 공지 창을 띄웁니다. 파일이 없으면 아무것도 띄우지 않습니다. 릴리스는 필요 없습니다.

| 할 일 | 방법 |
|---|---|
| 올리기 | [main에 `ANNOUNCEMENT.md` 만들기](https://github.com/hanabi-flex/laftel-patches/new/main?filename=ANNOUNCEMENT.md) → 내용을 쓰고 커밋 |
| 고치기 | [`ANNOUNCEMENT.md` 편집](https://github.com/hanabi-flex/laftel-patches/edit/main/ANNOUNCEMENT.md). 내용이 바뀌면 '다시 보지 않기'를 누른 사람에게도 다시 나타납니다 |
| 내리기 | 파일을 지우거나 내용을 비웁니다 |

GitHub가 파일을 5분 동안 캐시하므로 반영까지 조금 걸립니다.

## 쓰는 법

```markdown
# 창 제목

내용입니다. **굵게**, [링크](https://example.com), `코드`를 쓸 수 있습니다.

## 소제목
- 목록
```

- 첫 줄이 `#` 제목이면 창 제목이 됩니다. 없으면 제목은 '공지'입니다.
- 표, 이미지, HTML은 지원하지 않습니다. `<!-- 주석 -->`과 이미지는 표시되지 않습니다. 링크는 `https://`로 시작하는 전체 주소만 됩니다.
- 주석만 고치면 바뀐 공지로 보지 않습니다.

## 주의

- **`main`에서만 고칩니다.** `dev`에서 고치면 다음 병합 때 충돌할 수 있습니다. push하면 Release 워크플로의 `backmerge`가 파일을 `dev`로 옮깁니다. 그 뒤 로컬 `dev`에서 `git pull --rebase`를 합니다.
- 커밋 메시지는 GitHub 기본값(`Create ANNOUNCEMENT.md`)이나 `chore: ...`를 씁니다. `feat`, `fix`, `bump`, `perf`로 시작하면 정식 릴리스가 만들어집니다. GitHub의 Revert 버튼도 릴리스를 만들 수 있으니 쓰지 않습니다.
- `[skip ci]`는 붙이지 않습니다. `backmerge`도 건너뜁니다.
- `main`의 Release 워크플로가 도는 동안에는 커밋하지 않습니다.
