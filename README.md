# 🌟 Glow Beauty Mentor — Trợ Lý Chăm Sóc Sắc Đẹp Toàn Diện

> **Glow Beauty Mentor** là một ứng dụng di động Android chuyên về thương mại điện tử mỹ phẩm, tích hợp công nghệ phân tích da thông minh bằng trí tuệ nhân tạo (AI). Dự án được thiết kế hiện đại, tối ưu trải nghiệm người dùng, hướng tới việc giúp người dùng dễ dàng theo dõi sức khỏe làn da và tìm kiếm những sản phẩm chăm sóc sắc đẹp phù hợp nhất.

---

## 📸 Tổng Quan & Công Nghệ Sử Dụng

Bộ công cụ phát triển và công nghệ cốt lõi được áp dụng trong dự án:

| Thành Phần | Công Nghệ & Công Cụ | Mô Tả |
| :--- | :--- | :--- |
| **Hệ Điều Hành** | ![Android](https://img.shields.io/badge/Android-3DDC84?style=flat-square&logo=android&logoColor=white) | Hỗ trợ tối thiểu Android 8.0 (API 26) trở lên |
| **Ngôn Ngữ** | ![Java](https://img.shields.io/badge/Java-ED8B00?style=flat-square&logo=openjdk&logoColor=white) | Ngôn ngữ lập trình hướng đối tượng chính của hệ thống |
| **UI/UX Design** | ![Material Design](https://img.shields.io/badge/Material_Design_3-757575?style=flat-square&logo=material-design&logoColor=white) | Thiết kế tràn viền (Edge-to-Edge) thời thượng |
| **Trình Quản Lý** | ![Gradle](https://img.shields.io/badge/Gradle-02303A?style=flat-square&logo=gradle&logoColor=white) | Build System sử dụng Kotlin DSL (`build.gradle.kts`) |
| **Môi Trường** | ![Android Studio](https://img.shields.io/badge/Android_Studio-3DDC84?style=flat-square&logo=android-studio&logoColor=white) | IDE phát triển chính thức |

---

## ✨ Các Tính Năng Nổi Bật

### 🔑 1. Hệ Thống Người Dùng & Bảo Mật
* **Đăng Nhập / Đăng Ký:** Luồng xác thực tài khoản chặt chẽ qua các màn hình chuyên dụng ([LoginActivity.java](file:///D:/PTPMTTBDD/Glow_beauty_mentor/app/src/main/java/com/example/glow_beauty_mentor/LoginActivity.java), [RegisterActivity.java](file:///D:/PTPMTTBDD/Glow_beauty_mentor/app/src/main/java/com/example/glow_beauty_mentor/RegisterActivity.java)).
* **Cá Nhân Hóa:** Lưu trữ và đồng bộ hóa thông tin cá nhân cùng avatar người dùng trên hệ thống.

### 🛍️ 2. Trải Nghiệm Mua Sắm Hiện Đại
* **Danh Mục Mỹ Phẩm Đa Dạng:** Phân loại sản phẩm trực quan gồm *Chăm sóc da (Skincare)*, *Trang điểm (Makeup)*, *Chăm sóc tóc (Haircare)*, *Nước hoa (Perfume)*, và *Son môi (Lipstick)*.
* **Tìm Kiếm & Bộ Lọc Nâng Cao:** Hỗ trợ tìm kiếm nhanh và lọc sản phẩm theo loại da, thương hiệu, mức giá.
* **Flash Sale Độc Quyền:** Khu vực khuyến mãi giới hạn giờ với đồng hồ đếm ngược sinh động.
* **Sản Phẩm Bán Chạy (Best Sellers):** Đề xuất những dòng mỹ phẩm thịnh hành được đánh giá cao nhất.

### 🤖 3. AI Skin Mentor (Điểm Nhấn Cốt Lõi)
* **Phân Tích Da Mặt Bằng Camera:** Tích hợp camera quét khuôn mặt người dùng thời gian thực.
* **Đánh Giá Chỉ Số Da:** Đưa ra phân tích về loại da (da dầu, da khô, da hỗn hợp) và các vấn đề về da (mụn, tàn nhang, lão hóa).
* **Đề Xuất Liệu Trình & Mỹ Phẩm:** Dựa trên kết quả phân tích để gợi ý các sản phẩm phù hợp nhất trong giỏ hàng.

---

## 🗺️ Luồng Hoạt Động Của Ứng Dụng (Application Flow)

Dưới đây là sơ đồ luồng điều hướng của người dùng khi trải nghiệm ứng dụng **Glow Beauty Mentor**:

```mermaid
graph TD
    A[🎬 Mở ứng dụng] --> B{Đã đăng nhập?}
    B -- Chưa --> C[🔑 Đăng Nhập / Đăng Ký]
    B -- Rồi --> E[🏠 Trang Chủ MainActivity]
    
    C -->|Tạo tài khoản mới| D[📝 Màn Hình Đăng Ký]
    D -->|Hoàn thành| C
    C -->|Đăng nhập thành công| E
    
    E --> F[🛍️ Mua Sắm & Lọc Sản Phẩm]
    E --> G[🤖 AI Skin Mentor]
    E --> H[💖 Danh Sách Yêu Thích]
    E --> I[👤 Hồ Sơ Cá Nhân]
    
    G -->|Quét & Phân tích da| J[📊 Nhận Gợi Ý Mỹ Phẩm]
    J -->|Thêm vào giỏ| F
```

---

## 📁 Cấu Trúc Thư Mục Quan Trọng

```text
Glow_beauty_mentor/
├── app/
│   ├── src/
│   │   └── main/
│   │       ├── AndroidManifest.xml          # Cấu hình app, khai báo Activity & Permissions
│   │       ├── java/com/example/glow_beauty_mentor/
│   │       │   ├── LoginActivity.java       # Điều khiển luồng đăng nhập
│   │       │   ├── RegisterActivity.java    # Điều khiển luồng đăng ký tài khoản
│   │       │   └── MainActivity.java        # Quản lý trang chủ và các sự kiện chính
│   │       └── res/                         # Tài nguyên giao diện (Layouts, Drawables, Values)
│   └── build.gradle.kts                     # Cấu hình build gradle cấp độ app
├── settings.gradle.kts                      # Khai báo các module của project
├── build.gradle.kts                         # Cấu hình Gradle chung cho toàn dự án
└── README.md                                # File giới thiệu dự án (bản hiện tại)
```

---

## 🛠️ Hướng Dẫn Cài Đặt & Chạy Thử

Để chạy thử nghiệm hoặc phát triển dự án này trên máy tính cá nhân của bạn, hãy thực hiện theo các bước sau:

### 1. Yêu Cầu Hệ Thống
* Đã cài đặt **JDK 17** hoặc mới hơn.
* **Android Studio** phiên bản Koala (hoặc mới nhất).
* Thiết bị giả lập (Emulator) chạy Android 8.0 trở lên hoặc thiết bị thật kết nối qua chế độ gỡ lỗi USB (USB Debugging).

### 2. Các Bước Thực Hiện
1. **Clone dự án về máy:**
   ```bash
   git clone https://github.com/your-username/Glow_beauty_mentor.git
   ```
2. **Mở dự án trên Android Studio:**
   * Chọn `File` -> `Open` -> Tìm đến thư mục `Glow_beauty_mentor`.
   * Chờ Android Studio đồng bộ hóa các tệp tin Gradle (Gradle Sync).
3. **Build & Run:**
   * Chọn thiết bị ảo hoặc thiết bị thật của bạn từ menu trên cùng.
   * Nhấn nút **Run (tam giác xanh)** hoặc sử dụng tổ hợp phím `Shift + F10` (Windows) / `Control + R` (macOS).

---

## 🚀 Định Hướng Phát Triển Tương Lai (Roadmap)

- [ ] **Kết nối Firebase Services:** Tích hợp Firebase Authentication để quản lý người dùng thực tế và Firebase Firestore để lưu trữ thông tin sản phẩm, đơn hàng.
- [ ] **Hoàn thiện mô hình AI Skin Mentor:** Kết hợp với các mô hình thị giác máy tính (như TensorFlow Lite) để chạy trực tiếp trên thiết bị, giúp quét mụn, nếp nhăn và bã nhờn một cách chính xác hơn.
- [ ] **Tích hợp Cổng Thanh Toán:** Hỗ trợ thanh toán điện tử thông qua Momo, ZaloPay hoặc thẻ ngân hàng nội địa.

---
☘️ *Dự án được xây dựng và tối ưu hóa phục vụ mục đích nghiên cứu, học tập cho sinh viên ngành Kỹ thuật Phần mềm.*

