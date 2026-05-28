<div align="center">
  
<h1>💎 RoyMineZone</h1>

<p>
  <img alt="Version" src="https://img.shields.io/badge/version-1.0-gold?style=for-the-badge"/>
  <img alt="Paper 1.19.4+" src="https://img.shields.io/badge/Paper-1.19.4%2B-F96854?style=for-the-badge&logo=spigotmc"/>
  <img alt="Java 17+" src="https://img.shields.io/badge/Java-17%2B-blue?style=for-the-badge&logo=openjdk"/>
  <img alt="License" src="https://img.shields.io/badge/license-MIT-green?style=for-the-badge"/>
  <a href="https://discord.gg/Gw7TtfgChC">
    <img alt="Discord" src="https://img.shields.io/badge/Discord-Join%20Server-5865F2?style=for-the-badge&logo=discord&logoColor=white"/>
</p>
    
</div>

**RoyMineZone** là một plugin quản lý vùng đào tài nguyên (Mine Zone) mạnh mẽ và hiện đại dành cho server Minecraft (Spigot/Paper). Plugin cho phép Admin dễ dàng tạo, quản lý và tùy chỉnh các khu vực tự động hồi phục tài nguyên với giao diện GUI trực quan và các hiệu ứng hiển thị 3D bắt mắt.

---

## ✨ Tính năng nổi bật

- 🏗️ **Quản lý Zone thông minh**: Tạo, xóa và chỉnh sửa các vùng đào tài nguyên một cách nhanh chóng.
- 🎨 **Giao diện GUI trực quan**: Tất cả các thiết lập từ khối block, thời gian reset đến hiệu ứng đều được thao tác qua Menu.
- 📊 **Hologram 3D (Display Entities)**: Hiển thị thông tin Mine Zone (tên, thời gian reset, phần trăm còn lại) bằng thực thể 3D hiện đại thay vì text truyền thống.
- ⏳ **Hệ thống Reset đa dạng**: 
    - Reset theo thời gian định sẵn.
    - Reset theo phần trăm block đã bị đào.
- 📢 **Thông báo nâng cao**: Hỗ trợ thông báo qua BossBar, Action Bar và Title khi Zone sắp sửa reset.
- ⚡ **Hiệu suất cực cao**: Tích hợp **FastAsyncWorldEdit (FAWE)** giúp hồi phục hàng triệu block trong nháy mắt mà không gây lag server.
- 🛠️ **Công cụ Wand tiện lợi**: Chọn tọa độ vùng bằng công cụ chuyên dụng tương tự WorldEdit.

---

## 🛠️ Yêu cầu hệ thống

*   **Phiên bản Minecraft**: 1.19.4 trở lên (Khuyến khích sử dụng Paper/Purpur).
*   **Java**: 17 hoặc mới hơn.
*   **Phụ thuộc (Tùy chọn)**: [FastAsyncWorldEdit](https://intellectualsites.github.io/download/fawe.html) (Để tối ưu hóa việc đặt block).

---

## 🚀 Cài đặt

1.  Tải file `RoyMineZone.jar` từ trang phát hành.
2.  Bỏ file vào thư mục `plugins` của server.
3.  Khởi động server để plugin tạo các file cấu hình.
4.  Cấu hình lại `config.yml`, `message.yml` nếu cần thiết và sử dụng lệnh `/rmz reload`.

---

## ⌨️ Lệnh và Quyền hạn

| Lệnh | Mô tả | Quyền hạn |
| :--- | :--- | :--- |
| `/rmz info` | Xem thông tin plugin | `royminezone.admin` |
| `/rmz wand` | Nhận công cụ chọn vùng | `royminezone.admin` |
| `/rmz create <id>` | Tạo một Zone mới từ vùng đã chọn | `royminezone.admin` |
| `/rmz edit <id>` | Mở GUI chỉnh sửa Zone | `royminezone.admin` |
| `/rmz list` | Xem danh sách các Zone hiện có | `royminezone.admin` |
| `/rmz reset <id>` | Ép buộc reset một Zone ngay lập tức | `royminezone.admin` |
| `/rmz teleport <id>`| Dịch chuyển đến tâm của một Zone | `royminezone.admin` |
| `/rmz remove <id>` | Xóa một Zone hoàn toàn | `royminezone.admin` |
| `/rmz reload` | Tải lại toàn bộ cấu hình | `royminezone.admin` |

---

## 📄 Giấy phép

Dự án này được bảo vệ bởi giấy phép **MIT License**. Bạn có thể tự do sử dụng và chỉnh sửa cho mục đích cá nhân.

---

## 📞 Hỗ trợ

Nếu bạn gặp lỗi hoặc có ý tưởng mới, hãy tạo một **Issue** trên GitHub hoặc liên hệ với tác giả:
- **Tác giả**: OreNai
- **GitHub**: [OreNai](https://github.com/OreNaiDauCac)

---
*Made with ❤️ by OreNai*
