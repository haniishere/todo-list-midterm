import fitz, html
from pathlib import Path
root=Path.cwd(); doc=fitz.open()
archive=fitz.Archive('/usr/share/fonts/truetype/noto')
css='''@font-face {font-family:FA; src:url(NotoSansArabic-Regular.ttf);}
@font-face {font-family:FA;src:url(NotoSansArabic-Bold.ttf);font-weight:bold;}
body,div,p {font-family:FA; font-size:12pt; line-height:1.65;}
div,p {text-align:right;} p {margin:0 0 8pt;} h1,h2,h3 {font-family:FA; color:#173750;text-align:right;margin:0 0 9pt;}
h1{font-size:23pt;} h2{font-size:16pt;} h3{font-size:13pt;} b{font-weight:bold;color:#173750;}
table{border-collapse:collapse;width:100%;} td,th{font-family:FA;font-size:10pt;padding:5pt;border:1px solid #c5d4df;text-align:right;}
th{background:#e5eff4;color:#173750;font-weight:bold;}'''
blue=(.09,.22,.32); light=(.90,.94,.96); muted=(.32,.40,.48)
def rtl(txt): return '<div dir="rtl" style="text-align:right;">'+txt+'</div>'
def put(page,rect,txt,minscale=.9):
 result=page.insert_htmlbox(fitz.Rect(rect),rtl(txt),css=css,archive=archive,scale_low=minscale)
 if result[0]<0: raise RuntimeError(f'Overflow page {page.number+1}: {txt[:75]}')
 return result
def p(text): return '<p>'+text+'</p>'
def en(s): return '<span dir="ltr">'+html.escape(s)+'</span>'
def page(title,land=False,kicker='گزارش میان‌ترم عملی | مدیریت کارهای روزانه'):
 w,h=(842,595) if land else (595,842)
 pg=doc.new_page(width=w,height=h)
 pg.draw_rect(fitz.Rect(0,0,w,10),color=blue,fill=blue)
 put(pg,(32,20,w-32,65),'<p style="font-size:10pt;color:#58758a;">'+kicker+'</p>',.95)
 put(pg,(32,58,w-32,108),'<h1>'+title+'</h1>',.83)
 pg.draw_line(fitz.Point(34,h-33),fitz.Point(w-34,h-33),color=(.80,.85,.89),width=.8)
 pg.insert_text((35,h-15),f'To Do List  |  {pg.number+1:02d}',fontname='helv',fontsize=9,color=muted)
 return pg
def body(pg,items):
 w,h=pg.rect.width,pg.rect.height
 put(pg,(40,122,w-40,h-53),''.join(items),.87)
def diagram(pg,name,area):
 src=fitz.open(root/'docs/diagrams'/f'{name}.pdf')
 pg.show_pdf_page(fitz.Rect(area),src,0,keep_proportion=True)
 src.close()
# Cover
pg=doc.new_page(width=595,height=842)
pg.draw_rect(fitz.Rect(0,0,595,17),color=blue,fill=blue)
pg.draw_rect(fitz.Rect(37,110,558,330),color=light,fill=light)
put(pg,(53,124,542,322),'<p style="font-size:13pt;color:#58758a;">دانشکده ریاضی و علوم کامپیوتر</p><h1 style="font-size:26pt;">گزارش میان‌ترم عملی فردی</h1><h2>اصول طراحی نرم‌افزار</h2><h2>مدیریت کارهای روزانه</h2>',.95)
pg.insert_text((55,365),'TO DO LIST',fontsize=22,fontname='hebo',color=blue)
put(pg,(40,405,555,645),p('<b>دانشجو:</b> عسل ابدالی')+p('<b>شماره دانشجویی:</b> ۴۰۲۱۳۴۰۱')+p('<b>استاد درس:</b> دکتر هانیه فلاح')+p('<b>سرتدریسیار:</b> امیر محمد ذاکر')+p('<b>فناوری:</b> زبان جاوا، رابط خط فرمان و ذخیره‌سازی درون‌حافظه‌ای'),.95)
pg.insert_text((45,675),'https://github.com/haniishere/todo-list-midterm',fontsize=12,fontname='helv',color=(.08,.35,.55))
pg.insert_link({'kind':fitz.LINK_URI,'from':fitz.Rect(42,655,555,683),'uri':'https://github.com/haniishere/todo-list-midterm'})
put(pg,(40,691,555,775),p('نشانی مخزن هدف برای تحویل؛ پس از انتشار و تأیید موفق اسکریپت GitHub قابل استفاده است.'),.96)
pg.draw_line(fitz.Point(40,802),fitz.Point(555,802),color=(.8,.85,.89))
pg.insert_text((40,823),'Software Design  |  Practical Midterm',fontsize=9,color=muted)
# Intro
pg=page('۱. مسئله و طراحی دامنه')
body(pg,[p('هدف پروژه ساخت برنامه‌ای برای مدیریت فهرست‌ها و کارهای شخصی است. برنامه از ثبت‌نام، ورود، خروج و عملیات فهرست و کار مطابق داستان‌های ۱ تا ۱۲ پشتیبانی می‌کند. داده‌های هر حساب فقط برای همان کاربر قابل مشاهده یا تغییر است.'),
'<h2>نقش‌ها و اشیای کاری</h2>',p('<b>مهمان:</b> ایجاد حساب و ورود؛ <b>کاربر:</b> مدیریت فهرست‌ها و کارهای خود پس از احراز هویت. اشیای کاری عبارت‌اند از حساب، نشست، فهرست و کار.'),
'<h2>موجودیت‌ها و اشیای مقداری</h2>',p(en('User, TodoList, Task')+' موجودیت با شناسهٔ مستقل هستند. '+en('Username, PasswordHash, ListName, TaskDetails')+' اشیای مقداری تغییرناپذیرند. جزئیات کار شامل عنوان، اولویت و موعد اختیاری است.'),
'<h2>روابط و قواعد مشترک</h2>',p('هر کاربر صفر تا چند فهرست و هر فهرست دقیقاً یک مالک دارد. هر فهرست صفر تا چند کار و هر کار دقیقاً یک فهرست دارد. نشست صفر یا یک کاربر فعال دارد. نام کاربری و نام فهرست پس از حذف فاصله ابتدا و انتها بررسی می‌شوند. در صورت نبود شناسه یا عدم مالکیت، پیام «مورد یافت نشد» نمایش داده می‌شود. عملیات ردشده داده‌ها را تغییر نمی‌دهند.'),
p('در صفحه‌های بعد برای هر داستان یک مسیر اصلی با فعالیت‌های شماره‌دار و مسیر جایگزین مجزا ارائه شده است. نمودار کلاس دامنه در بخش UML فیلدها، امضاها و تعدد روابط را نشان می‌دهد.')])
titles=['ثبت‌نام','ورود','خروج','ایجاد فهرست','مشاهده فهرست‌ها','حذف فهرست','افزودن کار','مشاهده کارهای فهرست','ویرایش کار','تغییر وضعیت','حذف کار','مشاهده کارهای عقب‌افتاده']
for i,title in enumerate(titles,1):
 pg=page(f'داستان دامنه {i:02d} | {title}',True,'مدل دامنه | مسیر اصلی و جایگزین')
 diagram(pg,f'domain-story-{i:02d}',(36,115,806,535))
# Architecture
pg=page('۲. پیاده‌سازی اولیه و بازطراحی')
body(pg,[p('نسخه اولیه در برچسب '+en('initial-version')+' ثبت شده است. مدل دامنه، رابط خط فرمان و راه‌اندازی جدا هستند، اما '+en('InitialService')+' تمام وظایف کاربردی را یکجا انجام می‌دهد و مستقیماً به ذخیره‌ساز '+en('MemoryStore')+' وابسته است.'),
'<h2>معماری لایه‌ای نسخه نهایی</h2>',p('<b>CLI:</b> دریافت و تبدیل ورودی، نمایش نتیجه و تأیید حذف؛ فقط واسط‌های عملیات کاربردی را فراخوانی می‌کند.'),p('<b>Application:</b> سرویس‌های حساب، فهرست و کار؛ بررسی نشست، مالکیت، قواعد کاربردی و هدایت مخزن. '+en('OwnedRecords')+' منطق مشترک کنترل مالکیت را متمرکز می‌کند.'),p('<b>Domain:</b> موجودیت‌ها و اشیای مقداری؛ کنترل اعتبار ساختاری و ساخت کار جدید هم‌هویت هنگام ویرایش یا تغییر وضعیت.'),p('<b>Repository / Infrastructure:</b> سه واسط مستقل به همراه پیاده‌سازی درون‌حافظه‌ای با '+en('LinkedHashMap')+' و شمارنده ID.'),p('<b>Composition root:</b> '+en('Main.create(Clock)')+' یک نشست و سه مخزن را می‌سازد و با سازنده به سرویس‌ها تزریق می‌کند.'),
'<h2>تصمیم‌های طراحی</h2>',p('هش رمز با PBKDF2-HMAC-SHA256، نمک تصادفی و مقایسه ثابت زمانی انجام می‌شود. تاریخ میلادی با LocalDate و Clock تزریق‌شده بررسی می‌شود. تعداد کار باقی‌مانده محاسبه می‌شود و فیلد تکراری ندارد. جزئیات معتبر پیش از replace ساخته می‌شود؛ در خطای اعتبارسنجی هیچ تغییر جزئی ثبت نمی‌شود.'),p('برنامه تک‌ریسمانی و درون‌حافظه‌ای است. پس از خروج از برنامه داده‌ها از بین می‌روند؛ این تصمیم مطابق صورت آزمون است.')])
pg=page('۳. انطباق با اصول SOLID')
body(pg,[ '<h2>SRP | مسئولیت واحد</h2>',p('سرویس حساب، فهرست و کار تفکیک شدند. CLI تنها ورودی و نمایش را مدیریت می‌کند. هر پیاده‌سازی مخزن فقط داده‌های نوع مربوط خود را نگه می‌دارد.'),'<h2>OCP | باز برای توسعه، بسته برای تغییر</h2>',p('برای افزودن ذخیره‌سازی جدید، پیاده‌سازی تازه‌ای برای واسط‌های مخزن ایجاد می‌شود و اتصال در Main تغییر می‌کند؛ قواعد سرویس دست‌نخورده باقی می‌ماند.'),'<h2>LSP | جایگزینی لیسکوف</h2>',p('هر پیاده‌سازی جایگزین باید قرارداد شناسه یکتا، عدم تغییر در رد عملیات و تمایز نتیجه خالی از خطا را رعایت کند. آزمون قرارداد، نمونه درون‌حافظه‌ای را بررسی می‌کند.'),'<h2>ISP | تفکیک واسط‌ها</h2>',p('عملیات CLI به سه واسط AccountOperations، ListOperations و TaskOperations تقسیم شده و واسط‌های ذخیره‌سازی نیز برای حساب، فهرست و کار مستقل‌اند.'),'<h2>DIP | وارونگی وابستگی</h2>',p('سرویس‌ها به واسط UserRepository، ListRepository و TaskRepository وابسته هستند و آن‌ها را از سازنده دریافت می‌کنند. Clock نیز تزریق می‌شود تا رفتار موعد قابل آزمون باشد.')])
# Responsibilities and comparison tables as individual rows readable.
rows=[
('۱','ثبت‌نام','نام و رمز؛ پیام','AccountService: trim، هش و یکتایی','User: findByUsername / create','ثبت معتبر، رد رمز کوتاه و نام تکراری'),
('۲','ورود','نام و رمز؛ نتیجه','تطبیق هش و ایجاد نشست','User: findByUsername','رد رمز/حساب نامعتبر، باقی ماندن مهمان'),
('۳','خروج','فرمان و پیام','پاک‌سازی Session','بدون دسترسی','ورود دوباره برای عملیات ۴ تا ۱۲'),
('۴','ایجاد فهرست','نام و ID','ListService: اعتبار و یکتایی مالک','List: findByOwner / create','نام ۱ تا ۴۰؛ رد نام تکراری'),
('۵','مشاهده فهرست‌ها','ID، نام و تعداد','شمارش کارهای انجام‌نشده','List: findByOwner; Task: findByList','تعداد صفر برای فهرست خالی'),
('۶','حذف فهرست','ID و علت رد','کنترل مالکیت و خالی بودن','List: findById / delete; Task: findByList','رد فهرست دارای هر نوع کار'),
('۷','افزودن کار','ID، عنوان، اولویت، موعد','TaskService: مالکیت و اعتبار جزئیات','List: findById; Task: create','عنوان معتبر، موعد معتبر، کار ناتمام'),
('۸','مشاهده کارها','ID و همه فیلدها','کنترل مالکیت','List: findById; Task: findByList','نمایش کار و پیام بدون مهلت'),
('۹','ویرایش کار','ID و فیلدهای جدید','کنترل وضعیت؛ اعتبار کامل','Task: findById / replace; List: findById','رد ویرایش نامعتبر بدون تغییر جزئی'),
('۱۰','تغییر وضعیت','ID و وضعیت مقصد','تغییر واقعی وضعیت','Task: findById / replace; List: findById','رد وضعیت یکسان و تغییر تعداد'),
('۱۱','حذف کار','ID و yes/no','مالکیت و تأیید','Task: findById / delete; List: findById','حذف در دو وضعیت؛ انصراف بدون تغییر'),
('۱۲','عقب‌افتاده','نمایش با نام فهرست','فیلتر و ترتیب تاریخ سپس ID','List: findByOwner; Task: findByList','فقط ناتمام و موعد قبل امروز')]
for start in (0,4,8):
 pg=page('۴. مسئولیت لایه‌ها و حفظ رفتار',False, f'داستان‌های {start+1} تا {start+4} | مقایسه نسخه اولیه و نهایی')
 lines=[p('قبل: تمام عملیات در InitialService و MemoryStore. بعد: سرویس‌های تفکیک‌شده و واسط‌های مخزن؛ خروجی و قواعد کاربردی حفظ شده‌اند.')]
 for num,title,cli,service,repo,result in rows[start:start+4]:
  lines.extend([f'<h3>داستان {num}  -  {title}</h3>',p('<b>CLI:</b> '+cli+' | <b>سرویس:</b> '+service),p('<b>مخزن:</b> '+en(repo)),p('<b>قبل و بعد:</b> '+result+'  -  '+en('PASS'))])
 body(pg,lines)
# Contract pages
pg=page('۵. قرارداد مخزن‌ها | حساب و فهرست')
body(pg,[p('در همه جست‌وجوهای تکی، Optional.empty نشان‌دهنده نبود نتیجه است. در جست‌وجوی چندتایی، فهرست خالی عادی است. شکست دسترسی یا نگهداری داده با DataAccessException گزارش می‌شود و با «مورد یافت نشد» یکسان نیست.'),
'<h2>UserRepository</h2>',p(en('findByUsername(Username): Optional<User>')+'  -  نام معتبر؛ یافتن حساب یا empty؛ بدون تغییر.'),p(en('create(Username, PasswordHash): User')+'  -  نام یکتا و هش معتبر؛ ایجاد ID جدید و ذخیره حساب. نام تکراری در سطح مخزن خطای قرارداد است.'),
'<h2>ListRepository</h2>',p(en('findById(long): Optional<TodoList>')+'  -  شناسه فهرست؛ نتیجه موجود یا empty؛ بدون تغییر.'),p(en('findByOwner(long): List<TodoList>')+'  -  ID مالک؛ snapshot فهرست‌های مالک یا فهرست خالی.'),p(en('create(long, ListName): TodoList')+'  -  مالک معتبر و نام یکتای فهرست؛ ایجاد و تخصیص ID.'),p(en('delete(long): void')+'  -  سرویس باید مالکیت و نبود هر نوع کار را تأیید کند؛ موفقیت یعنی حذف فهرست موجود. حذف ID غایب در سطح مخزن خطاست.')])
pg=page('۵. قرارداد مخزن‌ها | کار و خطاها')
body(pg,['<h2>TaskRepository</h2>',p(en('findById(long): Optional<Task>')+'  -  ID کار؛ نتیجه موجود یا empty؛ بدون تغییر.'),p(en('findByList(long): List<Task>')+'  -  ID فهرست؛ snapshot کارها یا فهرست خالی.'),p(en('create(long, TaskDetails): Task')+'  -  فهرست موجود و جزئیات معتبر؛ ایجاد کار ناتمام با ID یکتا.'),p(en('replace(Task): Task')+'  -  وجود ID و ثابت بودن listId؛ جایگزینی کامل و بازگشت کار جدید. در صورت غیبت یا تغییر فهرست قرارداد نقض و عملیات رد می‌شود.'),p(en('delete(long): void')+'  -  کار موجود؛ مالکیت و تأیید در سرویس بررسی شده؛ حذف کار. ID غایب خطای قرارداد است.'),'<h2>ضمانت‌ها</h2>',p('نتیجه‌های چندتایی snapshot تغییرناپذیر هستند. رکوردهای دامنه نیز تغییرناپذیرند. بررسی مالکیت مسئولیت سرویس است. خطاهای ذخیره‌سازی عادی از نتیجهٔ خالی متمایزند. اجرای تک‌ریسمانی، اعتبارسنجی پیش از write و جایگزینی یک‌مرحله‌ای از تغییر جزئی در عملیات ردشده جلوگیری می‌کنند. آزمون RepositoryContractTest علاوه بر رفتار مخزن درون‌حافظه‌ای، خرابی مصنوعی مخزن کاربر را شبیه‌سازی می‌کند.')])
# Final UML
uml=[('class-domain','۶. UML | نمودار کلاس دامنه','موجودیت‌ها، اشیای مقداری، روابط و تعدد آن‌ها.'),('class-services','۶. UML | نمودار کلاس سرویس و رابط','رابط خط فرمان به واسط‌های عملیاتی وابسته است؛ سه سرویس مجزا قواعد کاربردی را اجرا می‌کنند.'),('class-repositories','۶. UML | نمودار کلاس مخازن','پیاده‌سازی‌های درون‌حافظه‌ای واسط‌های مربوطه را محقق می‌کنند.'),('object','۶. UML | نمودار شیء','نمونه از نشست کاربر alice با فهرست Study و دو کار دارای شناسه متفاوت.'),('activity-edit','۶. UML | نمودار فعالیت','سناریوی ویرایش کار: بررسی ورود، مالکیت، وضعیت و اعتبار مقادیر قبل از جایگزینی.'),('component','۶. UML | نمودار کامپوننت','وابستگی‌های لایه‌ها و قراردادها؛ Main تنها نقطهٔ اتصال پیاده‌سازی‌هاست.'),('deployment','۶. UML | نمودار استقرار','استقرار تک‌گرهی در رایانهٔ کاربر؛ داده‌ها در حافظهٔ JVM هستند.'),('sequence-add','۶. UML | نمودار توالی (امتیازی)','سناریوی افزودن کار موفق، از ورودی CLI تا ایجاد کار در مخزن.')]
for name,title,caption in uml:
 land=name not in ('class-domain','activity-edit','object','deployment')
 pg=page(title,land,'نمودارهای هماهنگ با نسخه نهایی')
 w,h=pg.rect.width,pg.rect.height
 diagram(pg,name,(30,110,w-30,h-100))
 put(pg,(38,h-91,w-38,h-40),p(caption),.9)
# test results
pg=page('۷. نتیجه آزمون‌ها و مدیریت نسخه')
body(pg,[p('آزمون AcceptanceTest مشترک، ۱۲ داستان کاربری را در نسخه اولیه و نهایی اجرا می‌کند. تاریخ مصنوعی قابل‌تغییر به کمک Clock، بررسی عقب‌افتادگی را مستقل از تاریخ سیستم می‌سازد.'),'<h2>نتیجه واقعی اجرا</h2>',p('<b>نسخه اولیه:</b> ۱۲ داستان PASS، مجموع ۶۵ assertion موفق.'),p('<b>نسخه نهایی:</b> ۱۲ داستان PASS، مجموع ۶۵ assertion موفق.'),p('<b>مقایسه:</b> خروجی متنی دو اجرای AcceptanceTest بدون اختلاف بود.'),p('<b>قرارداد مخازن:</b> ۱۶ assertion موفق؛ تمایز empty و DataAccessException، یکتایی و جایگزینی بررسی شدند.'),p('آزمون‌های مرزی مالکیت با دو کاربر، منع عملیات مهمان پس از خروج، مهلت نامعتبر، انصراف از حذف و ویرایش اتمی را نیز بررسی می‌کنند. خروجی‌ها در docs/tests ذخیره شده‌اند.'),'<h2>Git</h2>',p('مخزن محلی دارای main و develop و شش شاخه جدا برای طراحی دامنه، پیاده‌سازی اولیه، بازطراحی، UML، مدیریت نسخه و تحویل است. برچسب initial-version نسخه قبل از بازطراحی را مشخص می‌کند. پیام‌های commit انگلیسی با فعل امری و پیشوند استاندارد هستند.'),p('اسکریپت publish-github.ps1 برای انتشار در حساب شخصی، ایجاد و ادغام یک Pull Request برای هر شاخه در develop و سپس ادغام develop در main تهیه شده است. انتشار آنلاین تا اجرای موفق آن در حساب مالک تأیید نشده است.')])
pg=page('۸. راهنمای اجرا و جمع‌بندی')
body(pg,[p('پیش‌نیاز اجرا JDK 21 و ترمینال UTF-8 است. برنامه کتابخانه یا پایگاه داده خارجی ندارد. با شماره گزینه متناظر داستان کاربری انتخاب می‌شود. اولویت LOW/MEDIUM/HIGH و تاریخ با قالب YYYY-MM-DD وارد می‌شود. برای حذف موعد در ویرایش، علامت خط تیره و برای تأیید حذف، yes وارد می‌شود.'),
'<h2>Windows (PowerShell)</h2>',p(en('powershell -ExecutionPolicy Bypass -File .\\scripts\\run.ps1')),p(en('powershell -ExecutionPolicy Bypass -File .\\scripts\\test.ps1')),
'<h2>Linux / macOS</h2>',p(en('bash scripts/run.sh')),p(en('bash scripts/test.sh')),p(en('bash scripts/compare.sh')),
'<h2>جمع‌بندی</h2>',p('نسخه نهایی مسئولیت‌ها را تفکیک می‌کند، وابستگی به پیاده‌سازی ذخیره‌سازی را از سرویس‌ها حذف می‌کند و رفتار قابل مشاهده برنامه را حفظ می‌کند. نمودارهای editable DOT و نسخه مشاهده SVG/PDF، کد و آزمون‌ها و دستورالعمل Git در مخزن قرار دارند.'),
p('محدودیت عمدی: داده‌ها فقط در طول اجرای برنامه نگهداری می‌شوند. مخزن خصوصی برای حفاظت از اطلاعات دانشجو در نظر گرفته شده است؛ پیش از تحویل باید دسترسی استاد بررسی شود.')])
doc.set_metadata({'title':'To Do List - Software Design Practical Midterm','author':'عسل ابدالی','subject':'Domain design, implementation, SOLID refactoring, UML, verification'})
doc.save(root/'docs/report.pdf',garbage=4,deflate=True)
print('Pages',len(doc))
