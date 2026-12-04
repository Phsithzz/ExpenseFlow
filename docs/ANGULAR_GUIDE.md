# 🚀 คอร์สสอนเขียน Angular จาก 0: "อยากทำเว็บสักเว็บ ต้องสร้างไฟล์อะไร และเขียนยังไง?"

> **เป้าหมายของคู่มือนี้:** สอนวิธีคิด โครงสร้างไฟล์ และขั้นตอนลงมือเขียน Angular ตั้งแต่ยังไม่มีอะไรเลย จนได้เว็บที่มีระบบ **หน้า Login / Register** เชื่อมต่อกับ **Spring Boot Backend** ได้จริง

---

## 1. ปรับวิธีคิดก่อน: Angular มองเว็บยังไง? (Mental Model)

ถ้าเคยเขียนเว็บยุคก่อน:
* มีไฟล์ `login.html`, `register.html`, `dashboard.html` หลาย ๆ ไฟล์
* เวลาเขียน JavaScript ต้องคอยใช้ `document.getElementById('email').value` ไปดึงค่าจากช่องกรอก

**แต่ในโลกของ Angular:**
* **ทั้งเว็บมี HTML แค่หน้าเดียว** (`index.html`)
* หน้าจอต่าง ๆ ถูกมองเป็น **"จิ๊กซอว์" เรียกว่า Component** เช่น:
  * จิ๊กซอว์หน้า Login
  * จิ๊กซอว์หน้า Register
  * จิ๊กซอว์ Navbar
* มี **Router (เครื่องสลับร่าง)** คอยดู URL บนเบราว์เซอร์:
  * ถ้าผู้ใช้เข้า `/login` -> เอาจิ๊กซอว์ Login มาแปะ
  * ถ้าผู้ใช้กดไป `/register` -> ถอด Login ออก แล้วเอา Register มาแปะแทน โดยที่**หน้าเว็บไม่กระพริบรีเฟรชเลยสักวินาทีเดียว**
* **ไม่ต้องแตะ `document.getElementById` อีกต่อไป:** แค่ผูกตัวแปรใน TypeScript เข้ากับช่อง Input ใน HTML ผู้ใช้พิมพ์อะไร ตัวแปรในโค้ดจะเปลี่ยนตามอัตโนมัติ (Data Binding)

---

## 2. อยากทำเว็บสักเว็บ Angular ต้องมีไฟล์อะไรบ้าง? (4 เสาหลัก)

ทุก ๆ เว็บไซต์ที่คุณจะสร้างใน Angular จะประกอบด้วย **4 ส่วนหลัก** เสมอ:

```text
src/app/
 ├── models/        <-- 1. แบบจำลองข้อมูล (Interface / DTO) หน้าตาข้อมูลเป็นยังไง
 ├── services/      <-- 2. หน่วยต่อท่อ API (Service) ยิงขอข้อมูลจาก Spring Boot
 ├── pages/         <-- 3. หน้าจอแต่ละหน้า (Components) หน้าตา ปุ่ม ฟอร์ม
 └── app.routes.ts  <-- 4. แผนที่บอกทาง (Router) URL ไหนเปิดหน้าไหน
```

เปรียบเทียบกับฝั่ง Spring Boot ให้เห็นภาพทันที:
| ฝั่ง Spring Boot (Backend) | ฝั่ง Angular (Frontend) | หน้าที่ |
| :--- | :--- | :--- |
| `Users.java` (Entity / DTO) | `user.model.ts` (Interface) | กำหนดโครงสร้างข้อมูล |
| `UserService.java` | `auth.service.ts` | ประมวลผลและดึงข้อมูล |
| `UsersController.java` | `login.ts` (Component) | ตัวรับคำสั่งและส่งผลลัพธ์ |
| Endpoint URL mapping | `app.routes.ts` | จัดการเส้นทาง URL |

---

## 3. ขั้นตอนลงมือทำเว็บจริงทีละสเต็ป (Step-by-Step)

สมมติว่าเราจะทำระบบ **Login & Register** เชื่อมต่อกับ Backend ที่เราเพิ่งเขียนเสร็จ นี่คือขั้นตอนมาตรฐานที่โปรแกรมเมอร์ทำกันครับ:

---

### สเต็ปที่ 1: เปิดท่อให้ Angular ยิง HTTP ไปหา Backend ได้
โดยปกติ Angular จะไม่เปิดฟังก์ชันยิง API ไว้ตั้งแต่แรก เราต้องสั่งเปิดในไฟล์คอนฟิกก่อน:

📂 **เปิดไฟล์ `src/app/app.config.ts`** แล้วแก้ให้มี `provideHttpClient()`:

```typescript
import { ApplicationConfig, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideRouter } from '@angular/router';
import { routes } from './app.routes';
import { provideClientHydration } from '@angular/platform-browser';
import { provideHttpClient } from '@angular/common/http'; // <-- 1. นำเข้าตัวนี้

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideRouter(routes),
    provideClientHydration(),
    provideHttpClient() // <-- 2. ใส่ตัวนี้ลงไปใน providers
  ]
};
```

---

### สเต็ปที่ 2: สร้าง Model (หน้าตาข้อมูล ให้ตรงกับ Backend)
สร้างไฟล์ไว้บอก TypeScript ว่า ข้อมูลที่เราจะส่งไป Spring Boot มีฟิลด์อะไรบ้าง (เหมือน DTO)

📂 **สร้างไฟล์ `src/app/models/auth.model.ts`**:

```typescript
// ตรงกับ LoginRequest ใน Java
export interface LoginRequest {
  userId: string;
  password: string;
}

// ตรงกับ RegisterRequest ใน Java
export interface RegisterRequest {
  email: string;
  name: string;
  password: string;
}

// ตรงกับ ApiResponse ใน Java
export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
}
```

---

### สเต็ปที่ 3: สร้าง Service (ตัวแทนคุยกับ Backend)
ใน Angular เราจะไม่เขียนโค้ดยิง API ในหน้าจอตรง ๆ แต่จะรวมไว้ใน **Service** เพื่อให้เรียกใช้ง่ายและเป็นระเบียบ

รันคำสั่งใน Terminal:
```bash
npx ng g s services/auth
```
*(จะได้ไฟล์ `src/app/services/auth.service.ts`)*

📂 **เขียนโค้ดใน `src/app/services/auth.service.ts`**:

```typescript
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ApiResponse, LoginRequest, RegisterRequest } from '../models/auth.model';

@Injectable({
  providedIn: 'root' // ให้ Angular จัดการสร้าง Service ตัวนี้ตัวเดียวทั้งระบบ
})
export class AuthService {
  // ฉีด HttpClient เข้ามาใช้งาน
  private http = inject(HttpClient);

  // URL ของ Spring Boot Backend ที่เราตั้งไว้ที่ Port 8082
  private apiUrl = 'http://localhost:8082/api/auth';

  // ฟังก์ชันสมัครสมาชิก
  register(data: RegisterRequest): Observable<ApiResponse<any>> {
    return this.http.post<ApiResponse<any>>(`${this.apiUrl}/register`, data);
  }

  // ฟังก์ชันเข้าสู่ระบบ
  login(data: LoginRequest): Observable<ApiResponse<boolean>> {
    return this.http.post<ApiResponse<boolean>>(`${this.apiUrl}/login`, data);
  }
}
```

---

### สเต็ปที่ 4: สร้างหน้าจอ (Components)
เราจะสร้าง 2 หน้า คือหน้า **Login** และ **Register**

รันคำสั่งใน Terminal:
```bash
npx ng g c pages/login
npx ng g c pages/register
```
*(มันจะสร้างโฟลเดอร์ `login` และ `register` ภายในมีไฟล์ `.ts`, `.html`, `.css` ให้พร้อม)*

---

### สเต็ปที่ 5: เขียนโค้ดหน้า Login (สมอง + หน้าตา)

#### 1) ฝั่งสมอง 📂 `src/app/pages/login/login.ts` (หรือ `login.component.ts`):
```typescript
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms'; // สำคัญ: ต้องนำเข้าเพื่อใช้ [(ngModel)]
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { LoginRequest } from '../../models/auth.model';

@Component({
  selector: 'app-login',
  imports: [FormsModule, RouterLink], // นำเข้าเครื่องมือที่หน้านี้ต้องใช้
  templateUrl: './login.html',
  styleUrl: './login.css'
})
export class Login {
  private authService = inject(AuthService);
  private router = inject(Router);

  // ตัวแปรเก็บค่าจากช่องกรอก
  loginData: LoginRequest = {
    userId: '',
    password: ''
  };

  // ตัวแปรเก็บสถานะแจ้งเตือน (ใช้ signal ยุคใหม่)
  errorMessage = signal('');
  isLoading = signal(false);

  onLogin() {
    this.errorMessage.set('');
    this.isLoading.set(true);

    // เรียก Service ที่เราสร้างไว้ในสเต็ป 3
    this.authService.login(this.loginData).subscribe({
      next: (response) => {
        this.isLoading.set(false);
        if (response.success) {
          alert('เข้าสู่ระบบสำเร็จ!');
          // เมื่อล็อกอินผ่าน สั่งเปลี่ยนหน้าไปหน้าแรก
          this.router.navigate(['/']);
        }
      },
      error: (err) => {
        this.isLoading.set(false);
        this.errorMessage.set('อีเมลหรือรหัสผ่านไม่ถูกต้อง');
      }
    });
  }
}
```

#### 2) ฝั่งหน้าตา 📂 `src/app/pages/login/login.html` (หรือ `login.component.html`):
```html
<div class="login-container">
  <h2>เข้าสู่ระบบ (Login)</h2>

  <!-- กล่องแสดง Error ถ้ามีข้อความผิดพลาด -->
  @if (errorMessage()) {
    <div class="error-box">{{ errorMessage() }}</div>
  }

  <form (ngSubmit)="onLogin()">
    <div class="form-group">
      <label>อีเมล / User ID:</label>
      <!-- [(ngModel)] จะผูกค่าที่พิมพ์เข้ากับตัวแปร loginData.userId ใน TS ทันที -->
      <input type="text" [(ngModel)]="loginData.userId" name="userId" required />
    </div>

    <div class="form-group">
      <label>รหัสผ่าน:</label>
      <input type="password" [(ngModel)]="loginData.password" name="password" required />
    </div>

    <button type="submit" [disabled]="isLoading()">
      {{ isLoading() ? 'กำลังเข้าสู่ระบบ...' : 'เข้าสู่ระบบ' }}
    </button>
  </form>

  <p>ยังไม่มีบัญชีใช่ไหม? <a routerLink="/register">สมัครสมาชิกที่นี่</a></p>
</div>
```

---

### สเต็ปที่ 6: ผูกแผนที่นำทาง (Routing) ให้เปิดหน้าได้ตาม URL
เพื่อให้เบราว์เซอร์รู้ว่า เข้า URL ไหนให้เอา Component ตัวไหนมาแสดง

📂 **เปิดไฟล์ `src/app/app.routes.ts`**:

```typescript
import { Routes } from '@angular/router';
import { Login } from './pages/login/login';
import { Register } from './pages/register/register';

export const routes: Routes = [
  { path: '', redirectTo: 'login', pathMatch: 'full' }, // เข้าเว็บเฉย ๆ ให้เด้งไปหน้า login
  { path: 'login', component: Login },                  // URL: /login
  { path: 'register', component: Register },            // URL: /register
];
```

---

### สเต็ปที่ 7: จุดฉายภาพหน้าจอหลัก (`<router-outlet />`)
ไฟล์ `src/app/app.html` คือกรอบใหญ่สุดของเว็บ เราต้องบอก Angular ว่า *"เอาจิ๊กซอว์หน้าที่กำลังเปิดอยู่ มาฉายลงตรงนี้นะ"*

📂 **เปิดไฟล์ `src/app/app.html`**:
ลบโค้ดเริ่มต้นที่ Angular ให้มาออกทั้งหมด แล้วเหลือไว้แค่นี้:

```html
<!-- จิ๊กซอว์ของหน้า Login หรือ Register จะถูกนำมาสลับฉายตรงแท็กนี้ -->
<main>
  <router-outlet></router-outlet>
</main>
```

---

## 4. สรุปไวยากรณ์ HTML ใน Angular ที่คุณต้องใช้ 90% ของชีวิต (Cheat Sheet)

เวลาเขียน Angular ในไฟล์ HTML คุณจะเจอสัญลักษณ์พวกนี้บ่อยที่สุด:

1. **`{{ ตัวแปร }}` (Interpolation):** เอาตัวแปรใน TypeScript มาแสดงเป็นข้อความ
   ```html
   <p>สวัสดีคุณ {{ name }}</p>
   ```
2. **`[attribute]="ตัวแปร"` (Property Binding):** ส่งค่าไปคุมคุณสมบัติของ HTML แท็ก
   ```html
   <button [disabled]="isButtonDisabled">กด</button>
   ```
3. **`(event)="ฟังก์ชัน()"` (Event Binding):** ดักจับเหตุการณ์ เช่น การคลิก หรือส่งฟอร์ม
   ```html
   <button (click)="saveData()">บันทึก</button>
   ```
4. **`[(ngModel)]="ตัวแปร"` (Two-way Data Binding):** ผู้ใช้พิมพ์อะไรในกล่อง ตัวแปรในโค้ดเปลี่ยนตามทันที
   ```html
   <input [(ngModel)]="email" />
   ```
5. **`@if (เงื่อนไข) { ... } @else { ... }`:** สั่งแสดงหรือซ่อนบล็อกตามเงื่อนไข (แบบยุคใหม่)
   ```html
   @if (isLoggedIn) {
     <button>ออกจากระบบ</button>
   } @else {
     <button>เข้าสู่ระบบ</button>
   }
   ```
6. **`@for (item of items; track item.id) { ... }`:** วนลูปแสดงข้อมูลเป็นลิสต์
   ```html
   @for (user of usersList; track user.id) {
     <li>{{ user.name }} ({{ user.email }})</li>
   }
   ```

---

## 5. เรื่องต้องระวังสุด ๆ ระหว่างต่อ Angular กับ Spring Boot: ปัญหา "CORS Error"

เมื่อหน้าเว็บ Angular (`http://localhost:4200`) พยายามยิงไปหา Spring Boot (`http://localhost:8082`) 
เบราว์เซอร์จะบล็อกคำขอทันทีและฟ้องว่าติด **CORS (Cross-Origin Resource Sharing)** เพราะคนละ Port กัน!

**วิธีแก้ (ง่ายนิดเดียว):**
เปิดไฟล์ Controller ใน Spring Boot (`UsersController.java`) แล้วแปะ Annotation นี้ไว้เหนือคลาส:

```java
@CrossOrigin(origins = "http://localhost:4200") // อนุญาตให้ Angular ยิงเข้ามาได้
@RestController
@RequestMapping("/api/auth")
public class UsersController {
    // ...
}
```

---

## 6. สรุป Workflow เวลาเริ่มทำฟีเจอร์ใหม่ใน Angular

ทุกครั้งที่คุณคิดอยากทำหน้าใหม่ ให้จำ 4 สเต็ปสั้น ๆ นี้ไว้เสมอ:
1. **คิดโครงสร้างข้อมูล** -> สร้าง Interface ใน `models/`
2. **สร้างช่องทางยิง API** -> เพิ่มฟังก์ชันใน `services/`
3. **สร้างหน้าจอ** -> รันคำสั่ง `ng g c pages/...` ออกแบบ HTML/CSS และเขียน Logic
4. **ผูกเส้นทาง** -> นำ Component ไปใส่ใน `app.routes.ts`

แค่นี้คุณก็สามารถสร้างเว็บด้วย Angular ได้ทุกหน้าตามต้องการแล้วครับ! 🎯
