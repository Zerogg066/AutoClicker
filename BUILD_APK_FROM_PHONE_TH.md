# วิธีสร้าง APK ด้วยมือถืออย่างเดียว

1. ดาวน์โหลด ZIP นี้ แล้วแตกไฟล์ด้วยแอปจัดการไฟล์
2. เข้า https://github.com ผ่าน Chrome แล้วสมัคร/เข้าสู่ระบบ
3. กด + > New repository ตั้งชื่อ `AutoClicker` เลือก Public หรือ Private แล้ว Create repository
4. ในหน้า repo กด Add file > Upload files
5. อัปโหลด **เนื้อหาทั้งหมดในโฟลเดอร์ AutoClicker** (รวมโฟลเดอร์ `.github` ด้วย) ไม่ใช่อัปโหลด ZIP ทั้งก้อน จากนั้นกด Commit changes
6. เปิดแท็บ Actions ของ repo แล้วเลือก `Build AutoClicker APK`
7. กด Run workflow > Run workflow แล้วรอจนงานขึ้นเครื่องหมายเขียว
8. เปิดงานที่เสร็จแล้ว เลื่อนลงหัวข้อ Artifacts แล้วแตะ `AutoClicker-debug-apk` เพื่อดาวน์โหลด ZIP
9. แตก ZIP ที่ดาวน์โหลด จะได้ `app-debug.apk` แตะติดตั้ง (อาจต้องอนุญาต Chrome/Files ติดตั้งแอปที่ไม่รู้จัก)

หมายเหตุ: ถ้าอัปโหลดผ่านหน้าเว็บบนมือถือแล้วเลือกโฟลเดอร์ไม่ได้ ให้เปิด GitHub ใน Chrome > เมนู ⋮ > Desktop site แล้วอัปโหลดไฟล์/โฟลเดอร์จากตัวจัดการไฟล์
