# Mạch Sâu — mod Fabric cho Minecraft 1.21.11

Mod gốc về đào quặng hiếm. Đây không phải bản sao hay sản phẩm chính thức của REx: Reincarnated.

File cần lấy: `build/libs/machsau-1.0.0.jar` (không lấy file `-sources`).

## Cài đặt
Cài Fabric Loader (0.18.1 trở lên) cho 1.21.11, rồi bỏ `machsau-1.0.0.jar` và Fabric API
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

Giữ Shift để tắt đào 3x3.

### Lệnh
- `/machsau` — thông tin của bạn
- `/machsau sotay` — sổ sưu tầm
- `/machsau ban` — bán quặng đang cầm; `/machsau ban tatca` bán hết
- `/machsau nangcap` — +25% may mắn mỗi cấp (tối đa 20; giá 100 xu, gấp đôi mỗi cấp)
- `/machsau luanhoi` — mất xu và cấp may mắn, +50% may mắn vĩnh viễn (50.000 xu, gấp 5 mỗi lần)

## Hạn chế đã biết
Đá do người chơi đặt lại cũng được tính, nên có thể lợi dụng để "cày". Ô tên quặng và giao diện
chữ của mod chủ yếu là tiếng Việt.
