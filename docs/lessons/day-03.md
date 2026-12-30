# Bài 03 · IoC container và Bean

Identity có một bean `Clock` dùng UTC. Các nghiệp vụ tính thời hạn challenge có thể nhận `Clock` qua constructor. Test nghiệp vụ có thể cấp `Clock.fixed` để kiểm tra ranh giới hết hạn.

Chạy `.\mvnw.cmd -pl identity-service verify`. `ClockConfigurationTest` khởi tạo container và kiểm tra bean UTC được chia sẻ trong context. [Nguồn Bài 03](https://notebook.google.com/notebook/21794ba5-5603-49c1-ad6a-9b8d33b67318)
