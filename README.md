# Chrono Spire (Wear OS)

เกม **Card Rogue-lite แบบ Speed Turn-Based (ATB)** สร้างด้วย **Kotlin + Jetpack Compose for Wear OS** ออกแบบเฉพาะสำหรับ **Samsung Galaxy Watch Ultra (2025)** (จอ Super AMOLED 1.5" 480×480, ขอบไม่หมุน, พื้นดำ OLED `#000000` ประหยัดแบต)

## ฟีเจอร์หลัก
- **Speed Turn-Based (ATB):** ค่า `💨 SPD` ของฮีโร่ 3 ตัวและศัตรูคำนวณคิวออกเทิร์นจริง แสดงแถบคิว 5 ลำดับด้านบน
- **10 ฮีโร่ + 69 สกิล/การ์ด:**
  - ฮีโร่ 10 ตัว (6 ตัวเริ่ม + 4 ตัวลับปลดล็อกตามเงื่อนไข) พร้อม Passive Trait และท่าไม้ตาย `🌟 Ego Skill`
  - **50 สกิลเฉพาะตัวละคร** (ตัวละ 5 สกิล — เด็คส่วนตัวแยกของแต่ละตัวละคร)
  - **18 การ์ดทั่วไป (`🌐`)** วางขายในร้านค้าและดรอปหลังจบด่าน แตะ 1 ทีเลือกใส่เด็คตัวไหนก็ได้
- **อุปกรณ์ 18 ชิ้น (เปลี่ยนหรือขายเท่านั้น):** ไม่มีระบบตีบวกยุ่งยาก แตะ 1 ทีเทียบค่าพลัง `▲/▼` เพื่อเปลี่ยนใส่ให้ตัวที่ต้องการ หรือขายเป็นทองทันที
- **Wear OS Ergonomics:** ปัดซ้าย–ขวาเลือกการ์ดกลางจอ, แตะหรือปัดขึ้นเพื่อร่าย, แถบโค้งซ้าย = เลือด ❤️, แถบโค้งขวา = ความเครียด 💜, สั่น Haptic จริง, Auto-Save ต่อจากชั้นเดิมอัตโนมัติ

## วิธีบิลด์ & ติดตั้งลง Galaxy Watch Ultra (2025)
1. บิลด์ APK:
   ```bash
   gradle testDebugUnitTest assembleDebug
   ```
   ไฟล์ APK จะอยู่ที่ `app/build/outputs/apk/debug/app-debug.apk`
2. ติดตั้งลงนาฬิกาผ่าน Wireless Debugging (ADB):
   - บนนาฬิกา: **Settings → About watch → Software info** แตะ *Software version* 7 ครั้งเปิด Developer options
   - เข้า **Developer options → ADB debugging → Wireless debugging** แล้ว Pair & Connect จากคอมพิวเตอร์:
   ```bash
   adb pair <WATCH_IP>:<PAIR_PORT>
   adb connect <WATCH_IP>:<CONNECT_PORT>
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```
