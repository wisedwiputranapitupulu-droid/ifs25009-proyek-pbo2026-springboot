# PlantCare AI (Tahap 1 - 3: Clean Architecture + PostgreSQL + Vaadin 25 UI)

Aplikasi **Smart Botanical Assistant** berbasis **Java 25**, **Spring Boot 4.0.1**, **Vaadin 25**, dan **PostgreSQL** dengan **Clean Architecture**.

## Struktur Paket
- `domain/` — Entity (`User`, `Plant`, `CareLog`, `Diagnosis`), Exception (`DomainException`), dan Port Interface (`IUserRepository`, `IPlantRepository`, `ICareLogRepository`, `IDiagnosisRepository`, `IFileStorage`, `IAiDiagnosisService`).
- `usecase/` — Business Rules (`AuthUseCase`, `PlantUseCase`, `CareLogUseCase`, `DiagnosisUseCase`, `AdminUseCase`) & Seeder (`DemoDataSeeder`).
- `adapter/` — Implementasi JDBC PostgreSQL (`Jdbc*Repository`, `SchemaInitializer`), Penyimpanan Lokal (`LocalFileStorage`), dan Client Gemini Multimodal + Rule-based Fallback (`GeminiAiDiagnosisClient`).
- `framework/` — Keamanan Sesi & RBAC (`AuthSession`), Serving File Upload (`UploadResourceController`), serta Antarmuka Vaadin 25 (`MainLayout`, `DashboardView`, `CareLogView`, `DiagnosisView`, `ProfileView`, `LoginView`, `RegisterView`, `AdminUsersView`, `AdminActivitiesView`, `ImagePreviewDialog`).

## Cara Menjalankan
1. Buat database PostgreSQL bernama `plantcare` (atau sesuaikan di `.env`).
2. Jalankan aplikasi:
   ```bash
   mvn spring-boot:run
   ```
3. Buka `http://localhost:8080` dan login menggunakan akun demo bawaan:
   - **Admin**: `admin@plantcare.local` / `admin123`
   - **User**: `user@plantcare.local` / `user123`
