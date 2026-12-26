# Mạch Sâu — mod Fabric cho Minecraft 1.21.11

Mod gốc về đào quặng hiếm. Đây không phải bản sao hay sản phẩm chính thức của REx: Reincarnated.

## Build ra file .jar
Cách 1 (không cần cài gì): tạo repo trên GitHub, tải toàn bộ nội dung thư mục này lên
(nhớ cả thư mục ẩn `.github`), mở tab Actions, chờ "build" chạy xong rồi tải `machsau-jar`.

Cách 2 (trên máy): cài JDK 21 và Gradle 9.2.1, chạy `gradle build` trong thư mục này.
Hoặc mở thư mục bằng IntelliJ IDEA rồi chạy task `build`.

File cần lấy: `build/libs/machsau-2.0.0.jar` (không lấy file `-sources`).

## Cài đặt
Cài Fabric Loader (0.18.1 trở lên) cho 1.21.11, rồi bỏ `machsau-2.0.0.jar` và Fabric API
(bản 1.21.11) vào thư mục `mods`. Chơi server thì cả server lẫn người chơi đều phải cài.

## Cách chơi
Dùng cuốc đào đá tự nhiên (stone, deepslate, tuff, netherrack, end stone...) ở chế độ Survival.
Mỗi khối có cơ hội rơi quặng hiếm thẳng vào túi đồ.

| Tầng | Vị trí |
|---|---|
| Rêu | Overworld, Y >= 32 |
| Đá Lạnh | Overworld, Y từ 0 đến 31 |
| Vực Tối | Overworld, Y < 0 |
| Than Hồng | Nether |
| Hư Không | The End |

| Quặng | Tỉ lệ gốc | Giá (xu) | Nơi có |
|---|---|---|---|
| Sương Ngọc | 1/25 | 5 | Overworld |
| Đồng Đom Đóm | 1/80 | 15 | Overworld |
| Lam Triều | 1/400 | 80 | Đá Lạnh, Vực Tối |
| Huyết Lựu | 1/2.000 | 400 | Đá Lạnh, Vực Tối |
| Tro Phượng | 1/3.000 | 600 | Nether |
| Đá Trăng Khuyết | 1/10.000 | 2.000 | Vực Tối |
| Mảnh Hư Không | 1/15.000 | 3.500 | End |
| Tim Dung Nham | 1/40.000 | 9.000 | Nether |
| Lõi Sao Rơi | 1/250.000 | 60.000 | Vực Tối, Nether, End |
| Giọt Thời Gian | 1/5.000.000 | 1.500.000 | Mọi tầng |
| Vọng Âm Khởi Nguyên | 1/1.000.000.000 | 500.000.000 | Mọi tầng |

### Chế cuốc (bàn chế tạo, O = quặng, P = cuốc)
    O . O
    . P .
    O . O
- Cuốc Đom Đóm: 4 Đồng Đom Đóm + cuốc sắt. May mắn x2.
- Cuốc Triều Dâng: 4 Lam Triều + Cuốc Đom Đóm. x5, đào 3x3.
- Cuốc Sao Rơi: 4 Huyết Lựu ở 4 góc, 1 Đá Trăng Khuyết ở giữa hàng trên, Cuốc Triều Dâng ở chính giữa. x15, đào 3x3.

Giữ Shift để tắt đào 3x3.

### Lệnh
- `/machsau` — thông tin của bạn
- `/machsau sotay` — sổ sưu tầm
- `/machsau ban` — bán quặng đang cầm; `/machsau ban tatca` bán hết
- `/machsau nangcap` — +25% may mắn mỗi cấp (tối đa 20; giá 100 xu, gấp đôi mỗi cấp)
- `/machsau luanhoi` — mất xu và cấp may mắn, +50% may mắn vĩnh viễn (50.000 xu, gấp 5 mỗi lần)

## Mới trong bản 2.0
**Hạch Quặng.** Quặng từ Huyết Lựu trở lên không vào túi ngay mà ẩn sau lớp đá gần đó. Nghe nhịp đập, xem
khoảng cách trên màn hình rồi đào về phía đó. Đến gần, hốc đá sẽ mở ra và hiệu ứng bắt đầu. Chờ hết
hiệu ứng hoặc đập Hạch để nhận quặng. Mỗi người giữ tối đa 3 Hạch đang chờ, quá số đó quặng vào túi luôn.

**Cuốc Nhật Thực** (x40, đào 3x3x2). Bàn chế tạo, từ trên xuống:

    Tim Dung Nham | Lõi Sao Rơi  | Tim Dung Nham
    (trống)       | Cuốc Sao Rơi | (trống)
    Mảnh Hư Không | (trống)      | Mảnh Hư Không

**Khu Mỏ** (cần bật lệnh/OP):
- `/machsau mo tao [phút]` — tạo khối mỏ 17x17, sâu 30 ngay dưới chân, mặc định sụp sau 30 phút.
  Lệnh này THAY THẾ địa hình bên dưới (từ chối nếu có rương).
- `/machsau mo reset`, `/machsau mo xoa`, `/machsau mo ve` (về mặt mỏ, ai cũng dùng được).

**Xem thử hiệu ứng** (cần bật lệnh/OP): `/machsau thu 1` đến `/machsau thu 4`. Lệnh này cho quặng thật.

## Hạn chế đã biết
Đá do người chơi đặt lại cũng được tính, nên có thể lợi dụng để "cày". Ô tên quặng và giao diện
chữ của mod chủ yếu là tiếng Việt.
