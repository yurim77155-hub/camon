# CAM.ON

**카메라와 마이크로 함께 즐기는 2~4인 실시간 화상 파티게임**

![React](https://img.shields.io/badge/React-20232A?logo=react&logoColor=61DAFB)
![TypeScript](https://img.shields.io/badge/TypeScript-3178C6?logo=typescript&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?logo=springboot&logoColor=white)
![FastAPI](https://img.shields.io/badge/FastAPI-009688?logo=fastapi&logoColor=white)
![WebRTC](https://img.shields.io/badge/WebRTC-333333?logo=webrtc&logoColor=white)

회원가입 없이 방 코드나 초대 링크로 참여하고, 영상통화를 하면서 손동작·물건 인식·몸짓을 활용한 미니게임을 즐깁니다.

[지유림의 프로젝트 회고 및 상세 포트폴리오 ↗](https://yurim77155-hub.github.io/#camon)

> 6인 팀 프로젝트의 개인 포트폴리오용 공개본입니다. 팀의 공개 동의를 받아 원본의 현재 코드를 옮겼으며, 팀 전체의 구현과 개인의 담당 역할을 아래에 구분했습니다.
> 원본: [2026B110/CamOn](https://github.com/2026B110/CamOn) (비공개), 기준 커밋 `d1bdfc9d3a9cd5ada3198ef6e938bc36d52f835d`.

## 서비스

| 기능 | 내용 |
| --- | --- |
| 화상 대기방 | 게스트 세션, 코드·링크 입장, 카메라·마이크 설정, 실시간 영상·음성 |
| 손동작 배틀 | 손동작 콤보를 완성해 공격권을 얻고 상대와 대결하는 생존 게임 |
| 물건 가져오기 | 제시된 물건을 카메라에 보여주고 AI 인식 결과로 순위를 겨루는 게임 |
| 몸으로 말해요 | 한 명이 몸짓으로 표현하고 다른 참가자가 채팅으로 정답을 맞히는 게임 |
| 게임 코스 | 게임 순서와 세트를 구성하고 중간 결과·누적 순위·최종 결과 확인 |

## 담당 역할 — 지유림

**팀장 · 서비스 기획 · PM** · 6인 팀 · 2026.07–08

- 요구사항 명세 ID와 Jira Story를 1:1로 연결하고 개발 전 Epic 구조를 정리했습니다.
- 아키텍처·브랜치·이슈 작성 기준을 [AGENTS.md](AGENTS.md)로 통합해 팀원과 AI 코딩 에이전트의 작업 기준을 맞췄습니다.
- 완주율·이탈 위치·플레이 시간 수집을 설계하고 Metabase로 사용자 테스트 결과를 추적했습니다.
- 이탈 원인을 분석하고 제한시간, 인식 정책, 제시어 구성을 개선했습니다.

### 사용자 테스트를 통한 개선

| 변경 | 내용 |
| --- | --- |
| 제한시간 | 20초 → 40초 |
| 후속 참여 기회 | 첫 정답 이후 10초 유예 |
| 인식 정책 | 손 우선 인식 로직 적용 |
| 제시어 | 94개 → 226개 |

포트폴리오에 정리한 사용자 테스트 결과는 **완주율 76% → 87%, 이탈률 21% → 17%**입니다. 테스트 회차 간 관찰 결과이며, 각 변경의 독립적인 효과를 입증하는 A/B 테스트 수치는 아닙니다.

프로젝트 성과: **SSAFY 대전 1반 1등**.

관련 구현·문서:

- [플레이테스트 분석 설계](backend/docs/playtest-analytics.md)
- [대시보드 지표 쿼리](backend/docs/playtest-dashboard-queries.sql)
- [참가자 퇴장 처리 흐름](backend/docs/participant-leave-flow.md)
- [요구사항 명세](hand-gesture-recognition-mediapipe/요구사항명세서.md)

## 기술 구성

| 영역 | 기술 |
| --- | --- |
| Frontend | React · TypeScript · Vite · Zustand · PixiJS |
| Backend | Java 21 · Spring Boot · REST API · WebSocket/STOMP |
| 영상·음성 | LiveKit · WebRTC |
| 인식 | MediaPipe · SigLIP 2 · Python · FastAPI |
| 데이터·분석 | MySQL · Redis · Metabase |
| 배포 | Docker · Jenkins · Caddy |

```mermaid
flowchart LR
    U[참가자 브라우저] -->|REST / STOMP| B[Spring Boot]
    U <-->|영상 / 음성| L[LiveKit]
    U -->|물건 인식 요청| A[FastAPI / SigLIP 2]
    B --> R[(Redis)]
    B --> M[(MySQL)]
    M --> D[Metabase]
```

손동작 인식은 브라우저에서 수행합니다. 물건 인식은 AI 서버가 담당하고, 게임 상태와 점수 판정은 Spring 서버가 담당합니다.

## 코드 둘러보기

| 경로 | 내용 |
| --- | --- |
| [frontend/](frontend/) | 화상통화, 게임 화면, 손동작 인식, 실시간 서버 연동 |
| [backend/](backend/) | 방·세션·게임 진행, 점수, 분석 이벤트 관리 |
| [ai/](ai/) | 물건 인식 추론 서버 |
| [deploy/](deploy/) | 배포 구성과 분석 대시보드 도구 |
| [hand-gesture-recognition-mediapipe/](hand-gesture-recognition-mediapipe/) | 손동작 인식 프로토타입과 학습 코드 |

## 로컬 실행

Node.js 24, Java 21, Python 3.11 및 Docker 환경을 사용합니다. 영상통화를 위해 별도의 LiveKit 서버 또는 Cloud 프로젝트 설정이 필요합니다.

각 서비스의 `.env.example`을 복사해 로컬 값을 입력하세요. 예시의 `replace-me`는 실제 자격 증명이 아니며, `VITE_*`에는 비밀키를 넣지 않습니다.

| 서비스 | 실행 방법 |
| --- | --- |
| Frontend | [frontend/README.md](frontend/README.md) — `npm ci`, `npm run dev` |
| Backend | [backend/README.md](backend/README.md) — 인프라 설정 후 `./gradlew bootRun` |
| AI | [ai/README.md](ai/README.md) — 의존성 설치 후 `uvicorn app.main:app --host 0.0.0.0 --port 8100` |

로컬 인프라는 `backend/compose.yml`을 참고하세요. 세부 빌드·시연 절차는 [포팅 매뉴얼](exec/README.md)에 있습니다. 기존 팀 문서는 당시 환경과 작업 이력을 포함하므로 현재 공개본의 시작 경로는 이 README와 서비스별 실행 안내를 기준으로 합니다.

## 출처와 라이선스

- 본 저장소는 팀 전체의 코드를 담은 포트폴리오 공개본이며, 모든 기능을 개인이 단독 구현했다는 의미가 아닙니다.
- 손동작 인식 프로토타입은 [Kazuhito00/hand-gesture-recognition-using-mediapipe](https://github.com/Kazuhito00/hand-gesture-recognition-using-mediapipe)를 기반으로 합니다. 해당 디렉터리의 [원본 설명](hand-gesture-recognition-mediapipe/README.md)과 [Apache-2.0 라이선스](hand-gesture-recognition-mediapipe/LICENSE)를 유지했습니다.
- 외부 코드·모델·에셋은 각 원본의 이용 조건을 따릅니다. 저장소 전체에 새로운 오픈소스 라이선스를 부여하지 않았습니다.
