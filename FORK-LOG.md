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
