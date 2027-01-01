# معماری و قراردادها

## تفکیک لایه‌ها
- CLI: خواندن ورودی، تبدیل رشته به ID / Priority / LocalDate، نمایش پیام و نتیجه و اخذ تأیید حذف. هیچ مخزن یا Map را مستقیماً فراخوانی نمی‌کند.
- Application: عملیات کاربردی، Session، اعتبارسنجی مالکیت در OwnedRecords، اعمال قواعد بین موجودیت‌ها و مخزن.
- Domain: User، TodoList، Task و اشیای مقداری تغییرناپذیر. تغییر کار یک شیء جدید برمی‌گرداند؛ اعتبارسنجی همهٔ مقادیر پیش از جایگزینی.
- Repository ports: UserRepository، ListRepository، TaskRepository در application.repository.
- Infrastructure: LinkedHashMap و شمارندهٔ ID در سه adapter مستقل؛ داده‌ها در حافظهٔ JVM.
- Main: ساخت یک Session، سه مخزن و سه سرویس؛ تزریق از طریق constructor و اتصال به ConsoleUi.

## مسئولیت داستان‌ها
| US | CLI | Service | Repository |
|---|---|---|---|
| 1 | دریافت نام و رمز؛ پیام | AccountService: trim، اعتبارسنجی، هش و یکتایی | UserRepository.findByUsername/create |
| 2 | دریافت اعتبارنامه و پیام | AccountService: تطبیق هش و ثبت نشست | UserRepository.findByUsername |
| 3 | درخواست خروج و پیام | AccountService: پاک‌سازی Session | بدون دسترسی |
| 4 | دریافت نام، نمایش ID | ListService: ورود، نام معتبر و یکتایی مالک | ListRepository.findByOwner/create |
| 5 | نمایش شناسه/نام/تعداد و پیام خالی | ListService: شمارش کارهای انجام‌نشده | ListRepository.findByOwner, TaskRepository.findByList |
| 6 | گرفتن ID و نمایش علت رد | ListService: مالکیت و نبود هر نوع کار | ListRepository.findById/delete, TaskRepository.findByList |
| 7 | گرفتن ID، عنوان، اولویت، تاریخ | TaskService: مالکیت، TaskDetails و موعد | ListRepository.findById, TaskRepository.create |
| 8 | گرفتن ID و نمایش فیلدها | TaskService: مالکیت و خواندن کارها | ListRepository.findById, TaskRepository.findByList |
| 9 | گرفتن ID و فیلدهای اختیاری | TaskService: مالکیت، انجام‌نشده، اعتبار همه و ساخت جایگزین | TaskRepository.findById/replace, ListRepository.findById |
| 10 | گرفتن ID و وضعیت مقصد | TaskService: مالکیت و تغییر واقعی | TaskRepository.findById/replace, ListRepository.findById |
| 11 | گرفتن ID و تأیید yes/no | TaskService: مالکیت و رعایت تأیید | TaskRepository.findById/delete, ListRepository.findById |
| 12 | نمایش کارهای عقب‌افتاده با نام فهرست | TaskService: فیلتر و مرتب‌سازی بر اساس تاریخ/ID | ListRepository.findByOwner, TaskRepository.findByList |

## قرارداد دقیق واسط‌ها
تمام متدها در صورت شکست ذخیره‌سازی DataAccessException پرتاب می‌کنند. Optional.empty و فهرست خالی فقط برای نبود نتیجه هستند. خروجی فهرست‌ها snapshot غیرقابل‌تغییر است. رکوردهای دامنه تغییرناپذیرند. No null در نتایج؛ مقدار dueDate می‌تواند null باشد. مخزن مجوز کاربر را بررسی نمی‌کند؛ سرویس این مسئولیت را دارد. عملیات تک‌ریسمانی است؛ تغییرات ردشده پیش از فراخوانی write متوقف می‌شوند.

| واسط و متد | ورودی/پیش‌شرط | نتیجه موفق و اثر |
|---|---|---|
| UserRepository.findByUsername(Username) | نام معتبر | Optional<User>؛ بدون تغییر؛ empty=وجود ندارد |
| UserRepository.create(Username,PasswordHash) | نام یکتا و هش معتبر | User با ID جدید؛ ذخیره؛ تکراری=DataAccessException |
| ListRepository.findById(long) | شناسه | Optional<TodoList>؛ بدون تغییر |
| ListRepository.findByOwner(long) | ID مالک | List<TodoList>؛ خالی اگر فهرستی نیست |
| ListRepository.create(long,ListName) | مالک معتبر، نام معتبر و یکتا در مالک | TodoList با ID جدید؛ ذخیره |
| ListRepository.delete(long) | وجود، مالکیت و خالی بودن از قبل توسط سرویس بررسی شود | حذف؛ غایب=DataAccessException |
| TaskRepository.findById(long) | ID کار | Optional<Task>؛ بدون تغییر |
| TaskRepository.findByList(long) | ID فهرست | List<Task>؛ خالی اگر کاری نیست |
| TaskRepository.create(long,TaskDetails) | فهرست موجود و جزئیات معتبر | Task با ID یکتا و completed=false |
| TaskRepository.replace(Task) | ID موجود و listId ثابت، جزئیات معتبر | جایگزینی کامل و بازگرداندن شیء؛ در غیر این صورت DataAccessException |
| TaskRepository.delete(long) | وجود و مالکیت، تأیید کاربر در سرویس | حذف؛ غایب=DataAccessException |

## پنج اصل SOLID
- **SRP:** سرویس حساب، فهرست و کار از هم جدا هستند؛ UI مسئول نمایش؛ هر adapter مسئول مجموعهٔ خودش.
- **OCP:** برای ذخیره‌سازی متفاوت adapter جدیدی با همان واسط نوشته و در Main تزریق می‌شود؛ منطق کاربردی تغییر نمی‌کند.
- **LSP:** adapter جایگزین باید همان قرارداد empty/خطا، یکتایی ID و عملیات ذخیره‌سازی را رعایت کند؛ تست قرارداد نمونهٔ حافظه را بررسی می‌کند.
- **ISP:** رابط‌های کوچک AccountOperations/ListOperations/TaskOperations و سه واسط مخزن مستقل؛ سرویس حساب به متدهای کار وابسته نیست.
- **DIP:** AccountService/ListService/TaskService در سازنده واسط مخزن می‌گیرند، نه کلاس‌های InMemory. Clock نیز تزریق شده و تست موعد مستقل از تاریخ واقعی است.
