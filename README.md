# To Do List — میان‌ترم عملی اصول طراحی نرم‌افزار
**دانشجو: عسل ابدالی | شماره دانشجویی: ۴۰۲۱۳۴۰۱**

برنامهٔ خط فرمان مدیریت کارهای روزانه با Java، ذخیره‌سازی درون‌حافظه‌ای و معماری لایه‌ای. داده‌ها تا پایان اجرای برنامه در حافظه باقی می‌مانند. نسخهٔ نهایی شامل ۱۲ داستان کاربری، مخازن مستقل و تزریق وابستگی است.

## اجرا
پیش‌نیاز: **JDK 21** (Java و javac در PATH). هیچ کتابخانهٔ خارجی یا پایگاه داده‌ای لازم نیست.
در Windows PowerShell داخل پوشهٔ پروژه:
```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\run.ps1
```
در Linux/macOS:
```bash
bash scripts/run.sh
```

از منوی ۱ تا ۱۲ به ترتیب شمارهٔ داستان‌ها استفاده کنید. صفر خروج از برنامه است. ابتدا ثبت‌نام و سپس ورود کنید. اولویت: LOW / MEDIUM / HIGH. تاریخ میلادی با قالب YYYY-MM-DD (خالی یعنی بدون مهلت). هنگام ویرایش، ورودی خالی مقدار قبلی را نگه می‌دارد و خط تیره برای حذف مهلت است. وضعیت: DONE / TODO. پیش از حذف کار، yes یا no وارد کنید. رابط انگلیسی است و دو عبارت الزامی صورت سؤال به فارسی نمایش داده می‌شوند. برای نمایش فارسی از ترمینال UTF-8 استفاده کنید.

## آزمون
```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\test.ps1
```
```bash
bash scripts/test.sh
bash scripts/compare.sh
```
AcceptanceTest: 65 بررسی روی ۱۲ داستان کاربری؛ RepositoryContractTest: 16 بررسی قرارداد ذخیره‌سازی. خروجی اولیه و نهایی AcceptanceTest برابر است. نسخهٔ اولیه از tag **initial-version** قابل بازیابی است.

## ساختار پروژه
```
src/main/java/todo/
  Main.java                      # Composition root
  domain/                        # Entities, value objects, domain rules
  application/                   # Operation interfaces, services, session, DTOs
    repository/                  # Repository interfaces and DataAccessException
  infra/                         # In-memory implementations
  cli/                           # Console input and display
src/test/java/todo/               # Acceptance and repository contract tests
docs/
  domain.md                      # Domain model and story index
  architecture.md                # Responsibilities, contracts and SOLID
  behavior.md                    # Per-story before/after comparison
  diagrams/                      # Editable DOT + rendered SVG/PDF
  tests/                         # Actual test outputs
  git-workflow.md                # Version control
  report.pdf                     # Final report
scripts/                         # Run, test, comparison, GitHub publication
```

## طراحی
CLI فقط از واسط‌های عملیاتی موجود در AppServices استفاده می‌کند. سرویس‌ها به واسط‌های مخزن وابسته‌اند و پیاده‌سازی‌ها در Main تزریق می‌شوند. برای جست‌وجوی تکی Optional.empty و برای چندتایی فهرست خالی نتیجهٔ عادی است؛ DataAccessException نشان‌دهندهٔ خطای ذخیره‌سازی است.

## انتشار روی GitHub
مخزن هدف: https://github.com/haniishere/todo-list-midterm
در نسخهٔ استخراج‌شده از ZIP که پوشهٔ .git را دارد، با نصب Git و GitHub CLI و ورود به حساب haniishere:
```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\publish-github.ps1
```
اسکریپت مخزن خصوصی، main/develop و شاخه‌های مرحله‌ای را منتشر می‌کند؛ Pull Request واقعی می‌سازد و ادغام می‌کند. پیش از موفقیت اسکریپت، انتشار آنلاین تأیید نشده است. برای تحویل، در صورت نیاز دسترسی استاد را به مخزن خصوصی بدهید.
