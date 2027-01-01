# طراحی دامنه
## نقش‌ها و مفاهیم
- مهمان (Guest): ثبت‌نام و ورود؛ بدون نشست فعال.
- کاربر (User): مدیریت فهرست‌ها و کارهای متعلق به خودش.
- اشیای کاری: حساب کاربری، نشست، فهرست، کار، نام کاربری، رمز هش‌شده، نام فهرست، جزئیات کار.
- رابطه‌ها: هر کاربر صفر تا چند فهرست دارد؛ هر فهرست دقیقاً یک مالک و صفر تا چند کار دارد؛ هر کار دقیقاً به یک فهرست تعلق دارد. نشست در هر لحظه حداکثر یک کاربر احراز هویت‌شده دارد.
- موجودیت‌ها: User، TodoList، Task (هویت عددی مستقل).
- اشیای مقداری تغییرناپذیر: Username، PasswordHash، ListName، TaskDetails (عنوان، Priority، موعد اختیاری). Priority سه مقدار دارد؛ تاریخ از LocalDate استفاده می‌کند.
- شناسه‌ها در محدوده هر نوع یکتا هستند؛ شناسه کار در کل برنامه یکتاست. نام‌ها با حذف فاصله‌های ابتدا و انتها و با حساسیت به بزرگی حروف مقایسه می‌شوند.
- اعتبارسنجی ساختاری در اشیای مقداری؛ سیاست موعد با Clock تزریق‌شده در سرویس؛ اعتبارسنجی مالکیت و تغییر وضعیت در سرویس و دامنه.

## امضای مدل
- User(long id, Username username, PasswordHash passwordHash)
- TodoList(long id, long ownerId, ListName name)
- Task(long id, long listId, TaskDetails details, boolean completed)
- Task.edit(TaskDetails): Task — فقط کار انجام‌نشده.
- Task.changeStatus(boolean): Task — وضعیت یکسان رد می‌شود.
- TaskDetails(String title, Priority priority, LocalDate dueDate)
- TaskDetails.validateDeadline(Clock): void
- Username(String value)، ListName(String value)، PasswordHash(String value)
- Priority: LOW, MEDIUM, HIGH
- Session.signIn(long): void، Session.signOut(): void، Session.requireUser(): long

## داستان‌های دامنه
نمودارهای domain-stories-*.dot/PDF مسیر اصلی دارای فعالیت‌های شماره‌دار و مسیر جایگزین جداگانه را نشان می‌دهند.
