# 방울이 (DropPet) 💧

> **갤럭시 워치(Wear OS) 전용 원터치 수분 섭취 & 물방울 다마고치 트래커**

[![Wear OS](https://img.shields.io/badge/Wear%20OS-4%20%7C%205-0284C7?logo=android&logoColor=white)](https://developer.android.com/wear)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.20-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Compose for Wear OS](https://img.shields.io/badge/Compose%20for%20Wear%20OS-1.4.0-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/training/wearables/compose)

---

## ✨ 핵심 차별점

1. **실제 수분 흡수율(Hydration Factor) 반영 & 한국형 음료 프리셋**
   - **물 (100%)**: 기본 `+250ml` 충전
   - **아이스 아메리카노 (80%)**: 카페인 이뇨 작용 반영 `+284ml` (기본) / 카페인 엄격 모드 지원
   - **제로 콜라 (90%)**: `+320ml`
   - **단백질 쉐이크 (85%)**: `+255ml`
   - **에너지 드링크 (70%)**: `+175ml`
2. **5단계 물방울 정령(다마고치) 상태 변화**
   - `Lv.1 메마른 씨앗 (0~19%)` → `Lv.2 물방울 새싹 (20~49%)` → `Lv.3 생기 잎사귀 (50~79%)` → `Lv.4 수분 꽃봉오리 (80~99%)` → `Lv.5 만개한 정령 (100%+)`
3. **활동량 연동 동적 목표치 (Health Services API)**
   - 걸음 수(8,000보) 또는 활동 칼로리(400kcal) 초과 시 `"오늘 땀을 많이 흘렸으니 300ml 더 마셔요! 💧"` 목표량 자동 상향 (`+300ml` / `+600ml`)
4. **갤럭시 워치 4대 핵심 접점 연동**
   - **원터치 타일 (`TileService` / `ProtoLayout`)**: 스와이프 한 번으로 앱 실행 없이 1초 컷 기록
   - **워치 페이스 다마고치 컴플리케이션 (`SuspendingComplicationDataSourceService`)**: 시계 화면에서 5단계 정령 아이콘과 달성률 실시간 표시
   - **3페이지 스와이프 UI (`HorizontalPager`)**: 원형 워치 베젤 잘림/걸침 제로 최적화

---

## 🛠 아키텍처

- `:core:domain`: 순수 Kotlin 도메인 모델, 한국형 음료 흡수율 엔진, 정령 진화 및 활동량 보너스 산출기
- `:core:data`: Room DB(`intake_logs`, `daily_activity_goals`) 및 Preferences DataStore 기반 로컬 영속성 레이어
- `:wear`: Compose for Wear OS 메인 앱, 원터치 타일, 워치 페이스 컴플리케이션, Health Services 백그라운드 리스너
