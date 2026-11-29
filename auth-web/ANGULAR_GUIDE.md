# 🧭 คู่มือเริ่มต้น Angular ฉบับมือใหม่ (จาก 0 สู่เข้าใจภาพรวม)

> คู่มือนี้จัดทำขึ้นสำหรับผู้ที่ไม่เคยเขียน Angular มาก่อน และกำลังเปิดคลิปสอนเก่า (~5 ปีที่แล้ว) ควบคู่กับโปรเจกต์ **Angular 19+ (Modern Standalone)**

---

## 1. Angular คืออะไร และทำงานอย่างไร?

Angular เป็น **SPA (Single Page Application) Framework** ของ Google 
* **ต่างจากเว็บแบบเดิมยังไง?** เว็บแบบเดิมเวลากดเปลี่ยนหน้า เบราว์เซอร์จะโหลดหน้า HTML ใหม่ทั้งหน้า (จอกระพริบขาว)
* **Angular ทำงานยังไง?** มีไฟล์ HTML โหลดขึ้นมาเพียงไฟล์เดียว (`index.html`) จากนั้น Angular จะทำหน้าที่สลับสับเปลี่ยนชิ้นส่วนหน้าจอ (เรียกว่า **Component**) มาเสียบเข้า-ออกอย่างรวดเร็วโดยที่หน้าเว็บไม่ต้องรีเฟรชเลย
* **การคุยกับ Spring Boot:** Angular จะส่งคำขอแบบเบื้องหลัง (HTTP Request: GET, POST) ไปที่ Spring Boot Backend (`http://localhost:8082/...`) แล้วรับ JSON มาอัปเดตหน้าจอทันที

---

## 2. ผ่าโครงสร้างโฟลเดอร์ใน `auth-web` (ทีละชิ้นแบบเข้าใจง่าย)

```text
auth-web/
 ├── node_modules/       <-- คลังเก็บ Library ภายนอก (เหมือน ~/.m2 ใน Maven)
 ├── public/             <-- เก็บรูปภาพ, ไอคอน หรือไฟล์ Static ที่ไม่ต้องแปลง
 ├── src/                <-- โค้ดทั้งหมดของเราอยู่ที่นี่!
 │    ├── index.html     <-- หน้า HTML หน้าเดียวของทั้งระบบ
 │    ├── main.ts        <-- จุดเริ่มรันเว็บ (เหมือน public static void main ใน Java)
 │    ├── styles.css     <-- CSS ส่วนกลาง ใช้ได้กับทุกหน้าจอ
 │    └── app/           <-- หัวใจหลักของแอปพลิเคชัน
 │         ├── app.ts            <-- Component หลัก (Logic/TypeScript)
 │         ├── app.html          <-- Component หลัก (Template/HTML)
 │         ├── app.css           <-- สไตล์เฉพาะ Component หลัก
 │         ├── app.config.ts     <-- รวมการตั้งค่าระบบ (เช่น Router, HTTP)
 │         └── app.routes.ts     <-- จัดการเปลี่ยนหน้า URL (Routing)
 ├── angular.json        <-- ตั้งค่าโปรเจกต์ Angular ทั้งหมด
 └── package.json        <-- รายชื่อ Library และสคริปต์คำสั่งรัน (เหมือน pom.xml)
```

---

## 3. ทำความเข้าใจ Component (หน่วยย่อยที่สำคัญที่สุดใน Angular)

ใน Angular หน้าจอทุกอย่างจะถูกสร้างจาก **Component** ต่อ ๆ กันเหมือนตัวต่อเลโก้

1 Component ประกอบด้วย 3 ไฟล์เพื่อนซี้:
1. **`*.ts` (TypeScript):** เป็น **"สมอง"** เก็บตัวแปร ฟังก์ชัน การคำนวณ และการเรียก API
2. **`*.html`:** เป็น **"หน้าตา"** แสดงปุ่ม ฟอร์ม ตาราง
3. **`*.css`:** เป็น **"เสื้อผ้า"** ตกแต่งเฉพาะหน้านั้น ๆ (ไม่กวนหน้าอื่น)

### ตัวอย่างการส่งข้อมูลระหว่าง HTML กับ TS (Data Binding):
* **แสดงค่าตัวแปรบนจอ (Interpolation):**
  ```html
  <h1>ยินดีต้อนรับคุณ {{ username }}</h1>
  ```
* **ดักจับการคลิก (Event Binding):**
  ```html
  <button (click)="onLogin()">เข้าสู่ระบบ</button>
  ```
* **ผูกค่าใน Input กับตัวแปรไป-กลับ (Two-way Binding):**
  ```html
  <input [(ngModel)]="email" placeholder="กรอกอีเมล" />
  ```

---

## 4. ตารางเทียบจุดต่าง: คลิป 5 ปีที่แล้ว (เก่า) VS สิ่งที่อยู่ในเครื่องคุณ (ใหม่)

นี่คือจุดที่ทำให้คนดูคลิปเก่าสับสนที่สุด ให้ดูตารางนี้เป็นคัมภีร์แปลภาษาได้เลยครับ:

| เรื่องที่ต้องทำ | ในคลิป 5 ปีที่แล้ว (NgModule) | ยุคปัจจุบันในเครื่องคุณ (Standalone / Signal) |
| :--- | :--- | :--- |
| **ไฟล์ `app.module.ts`** | เป็นศูนย์กลาง ต้องคอย import ทุกอย่างที่นี่ | **ถูกยกเลิกแล้ว** แต่ละ Component ดูแลตัวเอง |
| **อยากเชื่อมต่อ API (HTTP)** | ไปแก้ที่ `app.module.ts`<br>ใส่ `HttpClientModule` | ไปแก้ที่ **`src/app/app.config.ts`**<br>ใส่ `provideHttpClient()` ใน `providers` |
| **อยากใช้ฟอร์ม `[(ngModel)]`** | ไปแก้ที่ `app.module.ts`<br>ใส่ `FormsModule` | ไปแก้ที่ **`*.ts` ของหน้านั้นโดยตรง**<br>ใส่ `FormsModule` ใน `@Component({ imports: [FormsModule] })` |
| **อยากสร้างหน้าใหม่** | ต้องสร้างและเอาชื่อไปลงทะเบียนใน `app.module.ts` | สร้าง Component ใหม่แล้วใช้งานได้ทันที |
| **ตัวแปร State เก็บค่า** | ประกาศตรง ๆ เช่น `title = 'auth-web';` | ใช้ **Signal** เช่น `title = signal('auth-web');` (ช่วยให้เว็บเร็วขึ้น) |

---

## 5. วิธีแก้ไฟล์ `app.config.ts` เพื่อให้ต่อ API กับ Spring Boot ได้ทันที

ในโปรเจกต์ `auth-web` ให้เปิดไฟล์ `src/app/app.config.ts` แล้วเพิ่ม `provideHttpClient()` ตามนี้:

```typescript
import { ApplicationConfig, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideRouter } from '@angular/router';
import { routes } from './app.routes';
import { provideClientHydration } from '@angular/platform-browser';
import { provideHttpClient } from '@angular/common/http'; // 1. import ตัวนี้

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideRouter(routes),
    provideClientHydration(),
    provideHttpClient() // 2. เพิ่มตัวนี้ลงใน providers
  ]
};
```
*(เมื่อใส่บรรทัดนี้แล้ว คุณจะสามารถฉีด `HttpClient` เข้ามาใช้ยิง POST ไปหา Spring Boot ได้ทันที เหมือนในคลิปสอนเป๊ะ ๆ)*

---

## 6. คำสั่ง Terminal สำคัญที่ต้องใช้บ่อย

เปิด Terminal ในโฟลเดอร์ `auth-web`:

1. **สั่งรันหน้าเว็บ:**
   ```bash
   npm start
   # หรือ ng serve
   ```
   จากนั้นเปิดเบราว์เซอร์ไปที่: `http://localhost:4200`

2. **สั่งสร้าง Component ใหม่ (เช่น หน้า Login / Register):**
   ```bash
   npx ng g c components/login
   npx ng g c components/register
   ```
   *(มันจะสร้างโฟลเดอร์พร้อมไฟล์ html, css, ts ให้ครบเซ็ต)*

3. **สั่งสร้าง Service สำหรับคุยกับ Backend:**
   ```bash
   npx ng g s services/auth
   ```
   *(จะได้ไฟล์ `auth.service.ts` สำหรับเขียนฟังก์ชันยิง API ไปที่ Spring Boot)*

---

## 7. ลำดับขั้นตอนแนะนำสำหรับการทำระบบ Auth

1. **เปิดรัน Backend (Spring Boot)** ไว้ที่ Port `8082`
2. **สร้าง Service ใน Angular:** สำหรับยิง `http.post('http://localhost:8082/api/auth/register', data)` และ `login`
3. **สร้างหน้า Login & Register:** ออกแบบ UI สวย ๆ แล้วผูกฟังก์ชันคลิกกับ Service
4. **ตั้งค่า Routing ใน `app.routes.ts`:** กำหนดให้ `/login` เปิดหน้า Login และ `/register` เปิดหน้า Register
