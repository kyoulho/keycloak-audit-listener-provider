# Keycloak Audit Listener Provider

[English](#english) | [한국어](#korean)

---

<a name="english"></a>
## English

### Overview
This Keycloak SPI automatically updates user attributes with timestamps for audit purposes. It tracks:
- `last_login_at`: When the user last logged in.
- `password_changed_at`: When the user last changed their password (via Account Console, Admin Console, or Reset Password flow).

### Features
- **Automatic Timestamping**: No manual intervention required.
- **Configurable Timezone**: Set the timezone via environment variable (default: `Asia/Seoul`).
- **Standard Attributes**: Uses standard attribute names for easy integration with other systems.

### User Profile Configuration (Optional)
By default, these attributes are stored as **Unmanaged Attributes**. To make them read-only for users and visible in the Admin Console with proper labels, configure the **User Profile**:

1. Go to **Realm Settings** > **User Profile**.
2. Create a new attribute:
    - **Name**: `last_login_at`
    - **Display name**: Last Login Time
    - **Permissions**:
        - User: [ ] Edit, [x] View (or uncheck View to hide from user)
        - Admin: [x] Edit, [x] View
3. Repeat for `password_changed_at`.
| Environment Variable | Description | Default |
| --- | --- | --- |
| `KC_AUDIT_TIMEZONE` | Timezone ID for timestamps (e.g., `UTC`, `Asia/Seoul`) | `Asia/Seoul` |

### Installation
1. Copy the JAR file to the `providers` directory of your Keycloak installation.
2. Run `kc.sh build`.
3. Enable the listener in **Realm Settings** > **Events** > **Event Listeners** > Add `audit-attr-listener`.

### Build
```bash
./gradlew shadowJar
```

---

<a name="korean"></a>
## Korean (한국어)

### 개요
이 Keycloak SPI는 감사(Audit) 목적으로 사용자 속성에 타임스탬프를 자동으로 업데이트합니다. 다음 정보를 추적합니다:
- `last_login_at`: 사용자의 마지막 로그인 시간.
- `password_changed_at`: 사용자가 마지막으로 비밀번호를 변경한 시간 (계정 콘솔, 관리자 콘솔, 비밀번호 찾기 등).

### 주요 기능
- **자동 타임스탬프**: 별도의 작업 없이 이벤트 발생 시 자동으로 속성이 업데이트됩니다.
- **타임존 설정 가능**: 환경 변수를 통해 저장될 시간대의 타임존을 설정할 수 있습니다 (기본값: `Asia/Seoul`).
- **표준 속성 사용**: 직관적인 속성 이름을 사용하여 다른 시스템과의 연동이 용이합니다.

### 사용자 프로필 설정 (선택 사항)
기본적으로 이 속성들은 **비관리 속성(Unmanaged Attributes)**으로 저장됩니다. 사용자가 수정하지 못하게 하고 관리자 콘솔에서 깔끔하게 보려면 **User Profile**을 설정하세요:

1. **Realm Settings** > **User Profile**로 이동합니다.
2. 새 속성을 생성합니다:
    - **Name**: `last_login_at`
    - **Display name**: 마지막 로그인 시간
    - **Permissions**:
        - User: [ ] Edit, [x] View (사용자에게 숨기려면 View 해제)
        - Admin: [x] Edit, [x] View
3. `password_changed_at`에 대해서도 동일하게 설정합니다.

### 설정
| 환경 변수 | 설명 | 기본값 |
| --- | --- | --- |
| `KC_AUDIT_TIMEZONE` | 타임스탬프에 사용할 타임존 ID (예: `UTC`, `Asia/Seoul`) | `Asia/Seoul` |

### 설치 방법
1. 빌드된 JAR 파일을 Keycloak의 `providers` 디렉토리에 복사합니다.
2. `kc.sh build` 명령을 실행합니다.
3. Keycloak 관리자 콘솔에서 **Realm Settings** > **Events** > **Event Listeners**로 이동하여 `audit-attr-listener`를 추가합니다.

### 빌드
```bash
./gradlew shadowJar
```

## License
MIT
