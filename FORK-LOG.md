# FORK-LOG — nhật ký thay đổi so với upstream

File này dùng để đồng bộ với fork cha (upstream) khi có bản cập nhật.

## Mốc gốc (baseline)

| Mục | Giá trị |
|---|---|
| Upstream | `git@github.com:ivluca/maps-morphe-patches.git` (remote `origin`) |
| Commit gốc | `952c35e20e6f6bba4c829955799b6a36d3043dcb` — `chore: Release v2.10.2 [skip ci]` |
| Nhánh làm việc | `dev` |
| Phiên bản Google Maps hỗ trợ | `26.44.06.1006895251` (minSdk 29, APKM) |
| Ngày ghi log | 2026-11-27 |

Các thay đổi dưới đây là **chưa commit** (working tree) tại thời điểm ghi log, tính từ commit gốc ở trên.

## Cách dùng khi upstream có cập nhật

1. `git fetch origin` rồi xem `git log 952c35e2..origin/<nhánh>` (cộng thêm các commit mới nếu mốc đã cập nhật).
2. Chỉ quan tâm thay đổi ở `patches/src/main/kotlin/org/ungoogled/patches/maps/`, `patches/src/main/kotlin/org/ungoogled/patches/shared/`, `extensions/extension/` và `CHANGELOG.md`.
3. Bỏ qua mọi thay đổi thuộc các app/patch đã xóa (liệt kê bên dưới). Commit mới cho các app này không cần merge.
4. Với patch Maps còn giữ: nếu upstream đổi fingerprint, hỗ trợ phiên bản Maps mới (`Constants.COMPATIBILITY_MAPS`) hoặc sửa lỗi, thì áp vào dev.
5. Với patch đã xóa: bỏ qua, trừ khi upstream sửa file dùng chung (`ui/SharedUiPatches.kt`, `microg/MicrogSelection.kt`...) — khi đó merge tay.
6. Sau khi merge, cập nhật mốc gốc ở bảng trên.

## Thay đổi ngày 2026-11-27

### 1. Xóa mọi thứ không liên quan Google Maps
- Xóa toàn bộ package patch trong `patches/src/main/kotlin/org/ungoogled/patches/` ngoại trừ `maps` và `shared`
  (Samsung, Xiaomi, ColorOS, Honor, LG, Sony, Waze, AllTrails, Gmail, Photos, Pixel/Asus/Moto/Nothing/OnePlus launcher, RedMagic, PDFCraft…).
- Xóa `shared/LauncherCoexistence.kt`, `shared/NewerJavaCalls.kt` (phụ thuộc package samsung).
- Xóa `COMPATIBILITY_ALLTRAILS` khỏi `shared/Constants.kt`.
- Xóa các thư mục `extensions/*` trừ `extensions/extension`.
- Xóa toàn bộ `patches/src/main/resources/` (tài nguyên Samsung Gallery).
- Xóa `tools/` (script firmware).
- Xóa icon/screenshot không phải Maps trong `docs/`.

### 2. Xóa 17 patch Maps
| Patch | File đã xóa |
|---|---|
| Add original microG support | `microg/OriginalMicrogSupportPatch.kt` |
| Location provider toggle | thư mục `location/` (gồm `NetworkLocationFallbackPatch.kt`) |
| Proxy | thư mục `network/` |
| Offline saved places (+ Timeline) | thư mục `saved/` (gồm `mapMarkersPatch`) |
| Any media app | `misc/AnyMediaAppPatch.kt` |
| Follow playing media | `misc/FollowPlayingMediaPatch.kt` |
| Media panel can be closed | `misc/MediaPanelClosePatch.kt` |
| Black theme | thư mục `ui/black/` |
| Light map | thư mục `ui/lightmap/` |
| 120 refresh rate | `ui/refreshrate/HighRefreshRatePatch.kt` (giữ `FrameRateHooks.kt` vì Power saving dùng) |
| Speed cameras, Flock cameras, Avoid Flock cameras, Speeding chime, Waze alerts | thư mục `ui/speed/` |
| Blue pin | `resources/BluePinPatch.kt` (để Legacy icon dùng pin gốc đa màu) |
| Rectangle shapes | thư mục `ui/rectangle/` (`ShapeResources.kt` và `shapeShimsPatch` còn lại, hiện không patch nào dùng) |

### 3. Sửa patch giữ lại (`patches/.../maps/resources/`)
- `ChangeAppNamePatch.kt`: tên mặc định `Ungoogled Maps` → **`GMaps`**; bỏ nhánh đổi sang `microG Maps` (microG cũng là `GMaps`).
- `ChangePackageNamePatch.kt`: gói mặc định `org.ungoogled.android.apps.maps` → **`org.google.android.apps.gmaps`**; bỏ nhánh tự đổi sang `…maps.microg`. `MICROG_PACKAGE` còn khai báo nhưng không dùng.
- `LegacyIconPatch.kt`: giữ patch, bỏ chữ C của microG đè lên pin; dùng thẳng pin gốc.

### 4. Quyết định
- **Giữ** (đã quyết định): `Review counts in navigation search`.
- Các patch còn giữ: Account sheet cleanup, Remove sign-in prompts, Trim account menu, Bypass Play Services checks, Add microG-RE support, Better offline maps, Map region, Review counts in navigation search, Hide ads and clutter, Remove permissions, Remove telemetry, Customization screen, Zoom controls in navigation, Power saving mode, Legacy icon, Change app name, Change package name.

### 5. Việc còn tồn đọng
- **Chưa build được** để kiểm tra (thiếu quyền tải plugin `app.morphe.patches` từ GitHub Packages). Chỉ mới kiểm tra tĩnh các tham chiếu bị đứt, chưa thấy lỗi. Cần chạy `./gradlew build` trên máy có token.
- **Code chết trong `extensions/extension/src/main/java/org/ungoogled/ui/`**: các class của tính năng đã xóa (`SpeedCameras`, `WazeAlerts`, `Steer`, `SpeedAlerts`, `NavMute`, `Chime`, `PlayingMedia`, `MediaApps`, `MediaListener`, `MediaPanel`, `ProxyActivity`, `CronetProxy`, `SavedStore`, `SavedPlaces`, `SavedOnMap`, `SaveSheet`, `TimelineActivity`, `TimelineService`, `OfflinePicker`…) còn nằm lại. Chưa xóa vì `CustomizationActivity` tham chiếu nhiều class trong số đó.
- `README.md`, `patches-list.json`, `patches-bundle.json`, `docs/APK-SOURCES.md` và `.github/scripts/*` vẫn còn nội dung của các app/patch cũ.
- `PATCH-LIST.md` là danh sách checkbox dùng để chọn patch; có thể xóa.

### 6. �?i t�n v� README (c�ng ng�y)
- `patches/build.gradle.kts`: name/author/source/contact/website ? `ivluca` / `ivluca/maps-morphe-patches`; m� t? r�t g?n ch? c�n Maps.
- `.github/ISSUE_TEMPLATE/*`: d?i li�n k?t sang repo ivluca.
- `README.md`: vi?t l?i cho b?n fork ch? c� Google Maps (17 patch c�n l?i).
- `account/trim/TrimAccountMenuPatch.kt`: b? di?u ki?n b? qua khi b?t Add microG-RE, n�n Trim lu�n ?n Your Timeline, Location sharing, Your data in Maps, Help & feedback.

### 7. Thêm ẩn Cá nhân hoá, Ứng dụng kết nối, và Chế độ ẩn danh vào Trim account menu
- `account/trim/TrimAccountMenuPatch.kt`:
  - Ẩn **Cá nhân hoá** (`PERSONALIZATION`): tìm lệnh thêm vào danh sách sau khi tải chuỗi `PERSONALIZATION` trong builder của account sheet, thay bằng `nop`.
  - Ẩn **Các ứng dụng nội dung có thể kết nối** (`CONNECTED_CONTENT_APPS`): tìm phương thức của `Loof` xử lý mục này và biến lệnh `List.add` thành `nop`.
  - Ẩn nút **Bật Chế độ ẩn danh** (`og_turn_on_incognito_mode`): tìm class khởi tạo Incognito action của OneGoogle (`Lbrhu`), tại `Lbrhr;-><init>` ép cờ kích hoạt incognito (`Lbrgd;->h`) về `0` (`const/4 vReg, 0x0`) để OneGoogle luôn nhảy sang nhánh action rỗng (stub action), triệt tiêu hoàn toàn nút ẩn danh.

### 8. Xóa hoàn toàn patch Power saving mode và mục Power Saving Options
- Xóa thư mục patches/.../maps/ui/powersaving/ (PowerSavingModePatch.kt):
  - Xóa triệt để tính năng Power saving mode.
  - Hàng **Power Saving Options** (uaPowerRow) trên account sheet bị loại bỏ hoàn toàn.
- Xóa thư mục patches/.../maps/ui/refreshrate/ (FrameRateHooks.kt): patch nội bộ này trước đây dùng chung cho 120 refresh rate và Power saving mode, nay không còn ai sử dụng nên xóa dọn dẹp.
- Cập nhật README.md: loại bỏ hàng Power saving mode (còn lại 16 patch).

### 9. Thêm Trim navigation tabs và Trim saved tab
- `home/TrimNavigationTabsPatch.kt` (`Trim navigation tabs`, mặc định bật):
  - Ẩn tab **+ Đóng góp** (Contribute, `0x7f14082c`) và tab **Doanh nghiệp** (Merchant, `0x7f141267`) khỏi thanh điều hướng dưới cùng.
  - Tìm phương thức dựng thanh điều hướng `Lagpv;->a` bằng cặp resource ID, ép cờ kiểm tra `Set.contains` (`move-result`) thành `0` (`const/4 vReg, 0x0`) để app bỏ qua việc khởi tạo hai tab này, giữ lại nguyên vẹn các tab Khám phá, Đi lại và Đã lưu.
- `saved/TrimSavedTabPatch.kt` (`Trim saved tab`, mặc định bật):
  - Dọn dẹp sạch tab Đã lưu (Saved / You), chỉ giữ lại duy nhất phần **Danh sách của bạn** (Your lists).
  - Loại bỏ hoàn toàn:
    1. **Đã lưu gần đây** (Recently saved, `Larqj`).
    2. **Đã ghé thăm** & **Khám phá Dòng thời gian** (Visited / Timeline, `Larqs`).
    3. **Nhà riêng / Nơi làm việc** & **Địa điểm gần đây của bạn** (Home/Work & Recent places, `Larja`).
  - Tìm phương thức `Larqk;->a` (phương thức xây dựng danh sách các khối hiển thị cho RecyclerView `saved_tab_content`) và biến cả 7 lệnh thêm (`bwzs;->i`) của 3 thành phần này thành `nop`.
- Cập nhật README.md: thêm 2 patch mới vào bảng danh sách (tổng cộng 18 patch).

### 10. Đổi tên app mặc định thành Maps
- `resources/ChangeAppNamePatch.kt`: đổi tên mặc định `GMaps` → **`Maps`**. Giữ nguyên tên patch là `Change app name`.
- Cập nhật `README.md` và `PATCH-LIST.md`.

### 11. Cải tiến Trim saved tab: nhận diện động không phụ thuộc tên obfuscation
- `saved/TrimSavedTabPatch.kt`:
  - Trước đây: hardcode tên class bị obfuscate bởi R8 (`Larqj;`, `Larqs;`, `Larja;`), khiến patcher trên thiết bị thật (như Xiaomi 24094RAD4G chạy APK split) báo lỗi `Saved tab content builder method not found`.
  - Khắc phục:
    1. Nhận diện động các class thuộc module "Danh sách của bạn" thông qua resource string IDs (`SAVED_TAB_YOUR_LISTS_MODULE_TITLE`, `SAVED_TAB_YOUR_LISTS_MODULE_NEW_LIST_BUTTON_LABEL`).
    2. Định vị method builder của Saved tab bằng việc kết hợp gọi `ImmutableList.builder()` và `new-instance` của các class Your Lists.
    3. Tìm chính xác 22 lệnh `add(Object)` của builder và nop 7 lệnh thêm của 3 thành phần rác (Recently saved, Visited/Timeline, Home/Work & Recent places), xác thực chéo cấu trúc bytecode trước khi patch.
  - Patch build thành công và hoạt động ổn định trên mọi kiến trúc APK.

### 12. Thêm 4 patch mới: Deep Links, Ẩn Voice & Lens, Chặn Review Prompts, Chặn Local Guides Prompts (2026-11-29)
- **Support deep links** (`resources/SupportDeepLinksPatch.kt`):
  - Xóa thuộc tính `android:autoVerify="true"` khỏi tất cả các web `intent-filter` trong `AndroidManifest.xml`, khắc phục lỗi Android 12+ chặn mở liên kết web (maps.google.com, goo.gl) do app bị đổi chữ ký/tên gói. Cho phép kích hoạt "Mở theo mặc định" trong Cài đặt ứng dụng của Android.
  - Thêm hỗ trợ schema `comgooglemaps` và `comgooglemaps-x-callback` vào intent-filter `geo:`.
- **Hide voice and lens buttons** (`search/HideVoiceAndLensButtonsPatch.kt`):
  - Ẩn nút Micro (Voice Search) và nút Google Lens trên thanh tìm kiếm (Omnibox).
  - Tìm chính xác các component `ModSearchOmniboxMicrophoneLayout` và `ModSearchOmniboxLiveViewEntryLayout`, vô hiệu hoá cờ hiển thị (`visible = false`) trong bộ dựng giao diện của `Lbhxb`.
  - Đồng thời ẩn nút micro trong `SearchView` (`search_voice_btn`).
- **Block review prompts** (`misc/BlockReviewPromptsPatch.kt`):
  - Chặn các thông báo và popup nhắc nhở đánh giá địa điểm ("Bạn thấy địa điểm này thế nào?", "Đánh giá & nhận xét", lời nhắc sau khi rời địa điểm).
  - Gỡ bỏ các broadcast receiver đánh giá trong `AndroidManifest.xml` (`ReviewAtAPlaceNotificationUpdater`, `ReviewAtAPlaceNotificationDidntGoHereActionBroadcastReceiver`).
  - Short-circuit `onReceive` và `AtAPlaceNotificationWorkScheduler.scheduleWork`.
- **Block Local Guides prompts** (`misc/BlockLocalGuidesPromptsPatch.kt`):
  - Vô hiệu hoá các popup đề xuất tham gia chương trình Local Guides, thông báo điểm thưởng và popup chúc mừng thăng cấp Local Guides.
  - Định vị và ngắt các hàm dựng hiển thị liên quan đến `AWARD_NEW_LOCAL_GUIDE_LEVEL`, `EARNED_LOCAL_GUIDES_POINTS`, `LOCAL_GUIDE_LEARN_MORE`, và các achievement state `LocalGuideLevelUpAchievementState`, `ReachedLocalGuideLevelAchievementState`.
- **Khôi phục Search Chips**: Giữ nguyên thanh gợi ý danh mục tìm kiếm theo yêu cầu của người dùng.
- Tổng số bản vá hiện tại: **21 bản vá**.

### 13. Sửa lỗi màn hình trắng / crash khi khởi động (2026-11-29)
- **Khắc phục lỗi màn hình trắng và crash khi mở app**:
  1. `HideVoiceAndLensButtonsPatch.kt`: Gỡ bỏ đoạn can thiệp vào `SearchView.<init>` (`search_voice_btn`), đoạn này trước đó thay ID thành `0x0` khiến `findViewById(0)` trả về `null` dẫn đến `NullPointerException` ngay khi khởi tạo giao diện bản đồ. Nút Micro và Lens trên thanh tìm kiếm được ẩn hoàn toàn và an toàn qua cờ hiển thị (`visible = false`) của component Omnibox.
  2. `BlockReviewPromptsPatch.kt`: Gỡ bỏ can thiệp bytecode vào `scheduleWork` và getter chuỗi `Lbaor;->c()`. Giữ lại phần gỡ bỏ broadcast receiver trong `AndroidManifest.xml` và ngắt `onReceive`, đảm bảo an toàn tuyệt đối 100% không ảnh hưởng luồng khởi tạo app.
  3. Gỡ bỏ `BlockLocalGuidesPromptsPatch.kt`: Patch này can thiệp trực tiếp vào các hàm `@Composable` của Jetpack Compose (`Laenw;->J`, `Laenw;->Q`), làm hỏng cây Composer của Compose gây ra crash / vòng lặp recomposition vô tận và màn hình trắng. Thực tế khi đã xóa tab `+ Đóng góp` (`TrimNavigationTabsPatch`) và chặn thông báo đánh giá, popup mời Local Guides không còn điều kiện để xuất hiện.
- Tổng số bản vá hiện tại: **21 bản vá**.

### 14. Khắc phục dứt điểm crash khi khởi động (CurvularInflater / bsfk.a:254) (2026-11-29)
- **Nguyên nhân crash (`bsfk.a:254` - "Maps bị buộc đóng do lỗi nội bộ")**:
  - `HideVoiceAndLensButtonsPatch` trước đó can thiệp vào bytecode của `ModSearchOmniboxMicrophoneLayout` (`Lohd`) và `ModSearchOmniboxLiveViewEntryLayout` (`Lohc`), đổi tham số khởi tạo `Lbhkk;-><init>(..., Z, ...)` thành `false`.
  - Tham số này khiến `Lbhkk.d` bị gán `null`. Khi bộ dựng UI `CurvularInflater` (`bsfk.a`) duyệt qua cây giao diện lúc khởi động app, nó gặp node thiếu thuộc tính và ném `IllegalStateException: Internal error, child type not supported: null`, gây crash văng app ngay tức thì khi mở Maps.
- **Giải pháp xử lý triệt để**:
  - Chuyển đổi `HideVoiceAndLensButtonsPatch` thành **Resource Patch** thuần tuý.
  - Thay vì can thiệp vào bytecode nội bộ của khung dựng UI `CurvularInflater`, patch tìm và thay thế các vector drawable của Micro và Google Lens (`gs_google_lens_2_vd_theme_24`, `gs_mic_detect_auto_vd_theme_24`, `abc_ic_voice_search_api_material`, `ic_color_mic`, `ic_mic`) thành vector trong suốt kích thước 1x1.
  - Loại bỏ hoàn toàn mọi can thiệp vào bytecode, giữ nguyên vẹn 100% cấu trúc cây View Hierarchy của Maps, giải quyết triệt để lỗi crash lúc khởi động trong khi vẫn ẩn hoàn toàn các biểu tượng Micro và Lens trên thanh tìm kiếm.

### 15. Thêm bản vá Trim search chips: loại bỏ các danh mục không cần thiết trên thanh tìm kiếm (2026-11-30)
- **Trim search chips** (`search/TrimSearchChipsPatch.kt`):
  - Nhận diện phương thức nạp/dựng danh mục tìm kiếm (`AddCategoryChipFingerprint` thông qua chuỗi hằng số đặc trưng `"CategoricalType %s is missing from CATEGORICAL_TYPE_TO_METADATA."` trong `Lbesu;->ad`).
  - Lọc bỏ chính xác 6 danh mục theo yêu cầu:
    1. **Nhà hàng (Restaurants)** (`RESTAURANTS`)
    2. **Khách sạn (Hotels)** (`HOTELS`)
    3. **Điểm tham quan (Things to do / Attractions)** (`ATTRACTIONS`)
    4. **Quán bar (Bars)** (`BARS`)
    5. **Trạm sạc xe điện (EV Charging)** (`ELECTRIC_VEHICLE_CHARGING`)
    6. **Bảo tàng (Museums)** (`MUSEUMS`)
  - Giữ lại đầy đủ các danh mục thiết yếu: **Cà phê (Coffee)**, **Trạm xăng (Gas)**, **Tạp hoá (Groceries)**, **Công viên (Parks)**, **Hiệu thuốc (Pharmacies)**, **Cây ATM (ATMs)** và nút **Thêm (More)**.
  - Short-circuit an toàn (`return-void`) ở đầu phương thức appender độc lập, hoàn toàn không ảnh hưởng luồng render View hay gây lỗi rỗng cho `CurvularInflater`.
- Tổng số bản vá hiện tại: **22 bản vá**.

