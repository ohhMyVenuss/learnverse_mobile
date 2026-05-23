# Cấu trúc dự án Android - LearnVerse Mobile 

Dự án **LearnVerse Mobile** được xây dựng trên nền tảng **Android Native (Kotlin)**, sử dụng giao diện **Jetpack Compose** và áp dụng kiến trúc **MVVM (Model-View-ViewModel)**.

Cấu trúc thư mục được phân chia theo chuẩn **Package by Feature** (Chia theo chức năng) nhằm tối ưu hóa việc mở rộng ứng dụng, dễ dàng bảo trì và làm việc nhóm.

---

##  Sơ đồ thư mục (Directory Tree)

Đường dẫn gốc: `app/src/main/java/com/vku.learnverse/`

```text
com.vku.learnverse/
│
├── MainActivity.kt               # Điểm neo khởi chạy ứng dụng, thiết lập Component gốc
├── LearnVerseApp.kt              # File Application class, cấu hình tổng (ví dụ: DI, Utils)
│
├── data/                         # 🗄 TẦNG DỮ LIỆU (Trung tâm xử lý data)
│   ├── local/                    # Dữ liệu lưu offline trên thiết bị
│   │   ├── datastore/            # Lưu trữ Token JWT, Settings (Dark/Light mode)
│   │   └── database/             # (Tương lai) Room DB lưu trữ Quiz offline
│   ├── remote/                   # Giao tiếp với Spring Boot Backend
│   │   ├── api/                  # Khai báo Retrofit Interfaces (AuthApi, QuizApi...)
│   │   └── dto/                  # Data Transfer Objects (Data class nhận/gửi JSON)
│   └── repository/               # Logic quyết định nguồn dữ liệu (Local hay Remote)
│
├── ui/                           #  TẦNG GIAO DIỆN & LOGIC UI
│   ├── theme/                    # Cấu hình Material Design 3
│   │   ├── Color.kt              # Bảng màu chủ đạo (Primary, Secondary...)
│   │   ├── Theme.kt              # Khởi tạo Theme tổng cho app
│   │   └── Type.kt               # Typography (Cấu hình Font chữ)
│   │
│   ├── components/               # UI tái sử dụng toàn cục (Dùng chung cho nhiều màn hình)
│   │   ├── PrimaryButton.kt      # Nút bấm chuẩn của app
│   │   ├── LoadingScreen.kt      # Màn hình/Icon xoay chờ API
│   │   └── TopNavBar.kt          # Thanh điều hướng trên cùng
│   │
│   ├── navigation/               # Quản lý luồng di chuyển (Routing)
│   │   ├── NavGraph.kt           # Bản đồ liên kết các màn hình Compose
│   │   └── Screen.kt             # Khai báo tên Route (Ex: "login_screen", "home_screen")
│   │
│   └── features/                 #  CÁC CHỨC NĂNG CỐT LÕI (Chia theo từng module)
│       ├── auth/                 # Xác thực người dùng (Login/Register)
│       │   ├── AuthViewModel.kt  # Logic đăng nhập, lưu token
│       │   ├── LoginScreen.kt    # UI màn hình Đăng nhập
│       │   └── RegisterScreen.kt # UI màn hình Đăng ký
│       │
│       ├── home/                 # Trang chủ hiển thị Lộ trình/Tiến độ học
│       │   ├── HomeViewModel.kt
│       │   └── HomeScreen.kt
│       │
│       ├── quiz/                 # Chức năng cốt lõi: Làm bài trắc nghiệm
│       │   ├── QuizViewModel.kt  # Logic tính điểm, trừ mạng (Hearts), đếm ngược
│       │   ├── QuizScreen.kt     # UI Làm bài thi
│       │   └── components/       # Các UI nhỏ chỉ dùng trong Quiz (QuizCard, ResultDialog)
│       │
│       └── profile/              # Quản lý cá nhân, nạp gói Premium
│           ├── ProfileViewModel.kt
│           └── ProfileScreen.kt
│
└── utils/                        # 🛠 CÔNG CỤ HỖ TRỢ
    ├── Constants.kt              # Chứa các hằng số (BASE_URL_SPRING_BOOT, API_KEY...)
    └── Extensions.kt             # Hàm tiện ích (Định dạng thời gian, chuỗi...)