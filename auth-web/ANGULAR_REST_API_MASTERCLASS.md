# 📘 คอร์สเขียนเว็บด้วย Angular & REST API ฉบับสมบูรณ์ (From Zero to Pro)

> **สำหรับ:** ผู้ที่ต้องการเรียนรู้การพัฒนา Frontend Web Application ด้วย Angular เพื่อเชื่อมต่อกับระบบหลังบ้าน (Backend REST API) แบบที่โปรแกรมเมอร์มืออาชีพใช้งานจริง

---

## สารบัญ
1. [ภาพรวม: ระบบเว็บสมัยใหม่ทำงานอย่างไร? (Client-Server Architecture)](#1-ภาพรวม-ระบบเว็บสมัยใหม่ทำงานอย่างไร)
2. [REST API 101: ภาษากลางที่หน้าบ้านคุยกับหลังบ้าน](#2-rest-api-101-ภาษากลางที่หน้าบ้านคุยกับหลังบ้าน)
3. [เสาหลักทั้ง 5 ของ Angular ที่ต้องรู้](#3-เสาหลักทั้ง-5-ของ-angular-ที่ต้องรู้)
4. [เจาะลึก HttpClient: การทำ CRUD ผ่าน REST API](#4-เจาะลึก-httpclient-การทำ-crud-ผ่าน-rest-api)
   - 4.1 การดึงข้อมูล (GET)
   - 4.2 การสร้างข้อมูลใหม่ (POST)
   - 4.3 การแก้ไขข้อมูล (PUT / PATCH)
   - 4.4 การลบข้อมูล (DELETE)
5. [การจัดการ State, Loading, และ Error ในหน้าจอ](#5-การจัดการ-state-loading-และ-error-ในหน้าจอ)
6. [การส่ง Token / Header และการใช้ HTTP Interceptor](#6-การส่ง-token--header-และการใช้-http-interceptor)
7. [การจัดการฟอร์ม (Angular Forms)](#7-การจัดการฟอร์ม-angular-forms)
8. [ระบบเปลี่ยนหน้า (Routing & Route Parameters)](#8-ระบบเปลี่ยนหน้า-routing--route-parameters)
9. [สูตรสำเร็จ 5 ขั้นตอน: เมื่อได้รับบรีฟให้ทำฟีเจอร์ใหม่ 1 ฟีเจอร์](#9-สูตรสำเร็จ-5-ขั้นตอนในการพัฒนาฟีเจอร์ใหม่)

---

## 1. ภาพรวม: ระบบเว็บสมัยใหม่ทำงานอย่างไร?

ในยุคปัจจุบัน การสร้างเว็บจะถูกแยกขาดจากกันชัดเจนเป็น 2 ฝั่ง:

```text
┌───────────────────────────────┐                  ┌───────────────────────────────┐
│       Frontend (Angular)      │                  │       Backend (REST API)      │
│  - รันอยู่บน Browser ของผู้ใช้   │  HTTP Request    │  - รันอยู่บน Server           │
│  - จัดการหน้าจอ, ปุ่มกด, อนิเมชัน │ ───────────────> │  - ต่อ Database, คิดเลข, กฎธุรกิจ │
│  - รับข้อมูลมาวาดลงจอ (Render)   │ <─────────────── │  - ส่งข้อมูลกลับเป็น JSON      │
└───────────────────────────────┘  HTTP Response   └───────────────────────────────┘
```

* **หน้าที่ของ Frontend (Angular):** ออกแบบ UI ให้สวยงาม, ดักจับการกระทำของผู้ใช้ (เช่น กดปุ่ม, พิมพ์ฟอร์ม), นำข้อมูลไปส่งให้ Backend และนำผลลัพธ์มาแสดงผล
* **หน้าที่ของ Backend (เช่น Spring Boot, Node.js):** ตรวจสอบความถูกต้อง, บันทึกลง Database, รักษาความปลอดภัย
* **สิ่งที่ทั้งสองฝั่งคุยกัน:** คุยกันผ่านตัวกลางที่เรียกว่า **JSON (JavaScript Object Notation)** เช่น:
  ```json
  {
    "id": 1,
    "title": "เรียนเขียน Angular",
    "completed": false
  }
  ```

---

## 2. REST API 101: ภาษากลางที่หน้าบ้านคุยกับหลังบ้าน

เวลา Angular จะคุยกับ Backend จะใช้โปรโตคอล **HTTP Methods (CRUD)** เสมอ:

| การกระทำ (CRUD) | HTTP Method | ตัวอย่าง Endpoint URL | ความหมาย |
| :--- | :--- | :--- | :--- |
| **C**reate | `POST` | `/api/products` | ขอสร้างข้อมูลใหม่ |
| **R**ead | `GET` | `/api/products` หรือ `/api/products/10` | ขอดึงรายการข้อมูล |
| **U**pdate | `PUT` / `PATCH` | `/api/products/10` | ขอแก้ไขข้อมูลรหัส 10 |
| **D**elete | `DELETE` | `/api/products/10` | ขอลบข้อมูลรหัส 10 |

### HTTP Status Code ที่ Frontend ต้องคอยดักฟัง:
* `200 OK` / `201 Created` : ทำงานสำเร็จ
* `400 Bad Request` : ส่งข้อมูลไปผิดรูปแบบ (เช่น ลืมกรอกอีเมล)
* `401 Unauthorized` : ยังไม่ได้ Login หรือ Token หมดอายุ
* `403 Forbidden` : สิทธิ์ไม่พอ (เช่น เป็น Member แต่อยากเข้าหน้า Admin)
* `404 Not Found` : หาข้อมูลหรือหน้านั้นไม่เจอ
* `500 Internal Server Error` : เซิร์ฟเวอร์หลังบ้านมีข้อผิดพลาด

---

## 3. เสาหลักทั้ง 5 ของ Angular ที่ต้องรู้

ทุกโปรเจกต์ของ Angular ถูกประกอบขึ้นจาก 5 ชิ้นส่วนนี้:

### 3.1 Component (ชิ้นส่วนหน้าจอ)
ประกอบด้วยไฟล์ `.html` (โครงสร้าง), `.css` (ความสวยงาม), และ `.ts` (สมอง/การคำนวณ)
```typescript
@Component({
  selector: 'app-user-card',
  templateUrl: './user-card.html',
  styleUrl: './user-card.css'
})
export class UserCard {
  name = 'สมชาย'; // ตัวแปรนี้จะเอาไปโชว์ใน HTML
}
```

### 3.2 Data Binding (การเชื่อมโยงข้อมูลระหว่าง HTML กับ TS)
* **นำตัวแปรไปโชว์ใน HTML (Interpolation):**
  ```html
  <h2>สวัสดีคุณ {{ name }}</h2>
  ```
* **ผูกตัวแปรเข้ากับ Attribute (Property Binding):**
  ```html
  <img [src]="profileImageUrl" [alt]="name" />
  <button [disabled]="isSubmitting">ยืนยัน</button>
  ```
* **ดักฟังเหตุการณ์การกด (Event Binding):**
  ```html
  <button (click)="handleClick()">กดฉันสิ</button>
  <input (input)="onTextChange($event)" />
  ```
* **พิมพ์ปุ๊บตัวแปรเปลี่ยนปั๊บ (Two-way Binding):**
  ```html
  <input [(ngModel)]="username" />
  ```

### 3.3 Interface / Model (โครงสร้างข้อมูลแบบ TypeScript)
ช่วยป้องกันบั๊ก โดยกำหนดว่า Object นี้จะต้องมีฟิลด์อะไรบ้าง และเป็นชนิดข้อมูลใด
```typescript
export interface Product {
  id: number;
  name: string;
  price: number;
  inStock: boolean;
}
```

### 3.4 Service (หน่วยจัดการตรรกะและเชื่อมต่อ API)
คลาสส่วนกลางที่ทำหน้าที่ไปยิง API แทนหน้าจอ เพื่อให้โค้ดหน้าจอสะอาดและนำฟังก์ชันกลับมาใช้ซ้ำได้
```typescript
@Injectable({ providedIn: 'root' })
export class ProductService {
  private http = inject(HttpClient);
  // ...
}
```

### 3.5 Dependency Injection (DI)
Angular มีระบบส่งต่อ Object ให้อัตโนมัติ โดยเราไม่ต้องพิมพ์คำสั่ง `new ProductService()` เอง แค่ใช้คำสั่ง:
```typescript
private productService = inject(ProductService);
```

---

## 4. เจาะลึก HttpClient: การทำ CRUD ผ่าน REST API

ในการทำเว็บจริง การยิง API คือ 80% ของงานทั้งหมด นี่คือโค้ดมาตรฐานสำหรับการทำ **CRUD (Create, Read, Update, Delete)** ครบทั้ง 4 แบบ:

### เตรียมพร้อม: เปิดใช้งาน HttpClient
ใน Angular รุ่นใหม่ ให้เปิดไฟล์ `src/app/app.config.ts` แล้วเพิ่ม `provideHttpClient()`:
```typescript
import { ApplicationConfig } from '@angular/core';
import { provideHttpClient } from '@angular/common/http';

export const appConfig: ApplicationConfig = {
  providers: [
    provideHttpClient() // สำคัญที่สุด! ถ้าไม่มีจะยิง API ไม่ได้
  ]
};
```

---

### โค้ด Service สมบูรณ์แบบ (ตัวอย่าง: ระบบจัดการสินค้า `ProductService`)

```typescript
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Product } from '../models/product.model';

@Injectable({
  providedIn: 'root'
})
export class ProductService {
  private http = inject(HttpClient);
  private baseUrl = 'https://api.example.com/api/products';

  // 1. READ ALL (GET): ดึงสินค้าทั้งหมด
  getProducts(): Observable<Product[]> {
    return this.http.get<Product[]>(this.baseUrl);
  }

  // 2. READ ONE (GET): ดึงสินค้าชิ้นเดียวตาม ID
  getProductById(id: number): Observable<Product> {
    return this.http.get<Product>(`${this.baseUrl}/${id}`);
  }

  // 3. CREATE (POST): เพิ่มสินค้าชิ้นใหม่
  createProduct(newProduct: Omit<Product, 'id'>): Observable<Product> {
    return this.http.post<Product>(this.baseUrl, newProduct);
  }

  // 4. UPDATE (PUT): แก้ไขข้อมูลสินค้าเดิม
  updateProduct(id: number, updatedData: Partial<Product>): Observable<Product> {
    return this.http.put<Product>(`${this.baseUrl}/${id}`, updatedData);
  }

  // 5. DELETE (DELETE): ลบสินค้า
  deleteProduct(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
```

---

### วิธีเรียกใช้งานใน Component (การ Subscribe ผลลัพธ์)

เมื่อ Service ส่งค่ากลับมาเป็น `Observable` เราต้องทำการ `.subscribe()` เพื่อรับข้อมูล:

```typescript
export class ProductList {
  private productService = inject(ProductService);

  products = signal<Product[]>([]);
  isLoading = signal(false);
  errorMessage = signal('');

  // ดึงรายการเมื่อเปิดหน้าเว็บ
  loadAllProducts() {
    this.isLoading.set(true);

    this.productService.getProducts().subscribe({
      next: (data) => {
        // เมื่อดึงข้อมูลสำเร็จ
        this.products.set(data);
        this.isLoading.set(false);
      },
      error: (err) => {
        // เมื่อเกิดข้อผิดพลาดจาก Backend
        this.errorMessage.set('ไม่สามารถโหลดข้อมูลสินค้าได้');
        this.isLoading.set(false);
        console.error(err);
      }
    });
  }

  // ลบสินค้า
  onDelete(id: number) {
    if (confirm('คุณต้องการลบสินค้านี้ใช่หรือไม่?')) {
      this.productService.deleteProduct(id).subscribe({
        next: () => {
          // ลบสำเร็จ ให้ตัดรายการออกจากหน้าจอทันที
          this.products.update(items => items.filter(p => p.id !== id));
          alert('ลบเรียบร้อยแล้ว');
        },
        error: (err) => alert('ลบล้มเหลว')
      });
    }
  }
}
```

---

## 5. การจัดการ State, Loading, และ Error ในหน้าจอ

เว็บที่ดีจะต้องบอกผู้ใช้เสมอว่า: **กำลังโหลดอยู่ไหม?**, **โหลดสำเร็จไหม?**, หรือ **พังเพราะอะไร?**

### ตัวอย่างการเขียน HTML แสดงผลตามสถานะ (Using Modern `@if`):

```html
<div class="container">
  <h1>รายการสินค้า</h1>

  <!-- 1. ถ้ากำลังโหลดข้อมูล ให้หมุน Spinner -->
  @if (isLoading()) {
    <div class="loading-spinner">กำลังโหลดข้อมูล กรุณารอสักครู่...</div>
  }

  <!-- 2. ถ้าเกิด Error ให้แสดงกล่องสีแดง -->
  @if (errorMessage()) {
    <div class="alert-danger">{{ errorMessage() }}</div>
  }

  <!-- 3. ถ้าโหลดเสร็จและมีข้อมูล ให้แสดงรายการ -->
  @if (!isLoading() && products().length > 0) {
    <div class="product-grid">
      @for (item of products(); track item.id) {
        <div class="card">
          <h3>{{ item.name }}</h3>
          <p>ราคา: {{ item.price | currency:'THB' }}</p>
          <button (click)="onDelete(item.id)">ลบ</button>
        </div>
      }
    </div>
  }

  <!-- 4. ถ้าโหลดเสร็จแต่ไม่มีข้อมูลเลย -->
  @if (!isLoading() && products().length === 0 && !errorMessage()) {
    <p class="empty-state">ยังไม่มีสินค้าในระบบ</p>
  }
</div>
```

---

## 6. การส่ง Token / Header และการใช้ HTTP Interceptor

เมื่อระบบมีระบบล็อกอิน (JWT Token) คำขอที่ส่งไปหา Backend จะต้องแนบ Header แบบนี้:
`Authorization: Bearer <TOKEN>`

แทนที่เราจะต้องมานั่งเขียนแนบ Token เองทุกฟังก์ชัน Angular มีเครื่องมือชื่อว่า **HttpInterceptor** ซึ่งเปรียบเหมือน **"ด่านตรวจคนเข้าเมือง"** ที่จะคอยแอบหยิบ Token ไปแปะในทุก Request ให้อัตโนมัติ!

### โค้ดสร้าง Auth Interceptor (`src/app/interceptors/auth.interceptor.ts`):
```typescript
import { HttpInterceptorFn } from '@angular/common/http';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  // ดึง Token ที่เก็บไว้ใน LocalStorage
  const token = localStorage.getItem('token');

  // ถ้ามี Token ให้โคลน Request แล้วใส่ Authorization Header เข้าไป
  if (token) {
    const clonedReq = req.clone({
      setHeaders: {
        Authorization: `Bearer ${token}`
      }
    });
    return next(clonedReq);
  }

  return next(req);
};
```

นำไปลงทะเบียนใน `app.config.ts`:
```typescript
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { authInterceptor } from './interceptors/auth.interceptor';

export const appConfig: ApplicationConfig = {
  providers: [
    provideHttpClient(
      withInterceptors([authInterceptor]) // ลงทะเบียนใช้งาน Interceptor
    )
  ]
};
```

---

## 7. การจัดการฟอร์ม (Angular Forms)

ใน Angular มีระบบฟอร์ม 2 แบบ:
1. **Template-Driven Forms (เหมาะสำหรับมือใหม่/ฟอร์มไม่ซับซ้อน):** ใช้ `[(ngModel)]`
2. **Reactive Forms (เหมาะสำหรับฟอร์มใหญ่ มีเงื่อนไขการ Validate เยอะ):** ใช้ `FormGroup` และ `FormControl`

### ตัวอย่าง Reactive Form (แบบมืออาชีพ):
```typescript
import { Component, inject } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';

@Component({
  imports: [ReactiveFormsModule],
  template: `
    <form [formGroup]="userForm" (ngSubmit)="onSubmit()">
      <div>
        <label>ชื่อผู้ใช้:</label>
        <input formControlName="username" />
        @if (userForm.get('username')?.invalid && userForm.get('username')?.touched) {
          <small class="error">กรุณากรอกชื่อผู้ใช้อย่างน้อย 3 ตัวอักษร</small>
        }
      </div>

      <div>
        <label>อีเมล:</label>
        <input type="email" formControlName="email" />
      </div>

      <button type="submit" [disabled]="userForm.invalid">ลงทะเบียน</button>
    </form>
  `
})
export class RegisterForm {
  private fb = inject(FormBuilder);

  userForm = this.fb.group({
    username: ['', [Validators.required, Validators.minLength(3)]],
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(6)]]
  });

  onSubmit() {
    if (this.userForm.valid) {
      console.log('ข้อมูลในฟอร์มพร้อมส่ง:', this.userForm.value);
    }
  }
}
```

---

## 8. ระบบเปลี่ยนหน้า (Routing & Route Parameters)

การสร้างเว็บที่มีหลายหน้า เช่น:
* `/products` -> ดูสินค้าทั้งหมด
* `/products/:id` -> ดูรายละเอียดสินค้ารายชิ้น (เช่น `/products/42`)
* `/login` -> หน้าล็อกอิน

### ตั้งค่าใน `app.routes.ts`:
```typescript
import { Routes } from '@angular/router';
import { ProductList } from './pages/product-list/product-list';
import { ProductDetail } from './pages/product-detail/product-detail';

export const routes: Routes = [
  { path: '', redirectTo: 'products', pathMatch: 'full' },
  { path: 'products', component: ProductList },
  { path: 'products/:id', component: ProductDetail }, // :id คือ Dynamic Parameter
];
```

### การดึงค่า `:id` จาก URL มาใช้งานใน `ProductDetail`:
```typescript
import { Component, inject, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

@Component({ ... })
export class ProductDetail implements OnInit {
  private route = inject(ActivatedRoute);
  private productService = inject(ProductService);

  ngOnInit() {
    // ดึงค่า id จาก URL เช่น /products/42 จะได้ id = '42'
    const id = Number(this.route.snapshot.paramMap.get('id'));
    if (id) {
      this.productService.getProductById(id).subscribe(product => {
        console.log('ข้อมูลสินค้า:', product);
      });
    }
  }
}
```

---

## 9. สูตรสำเร็จ 5 ขั้นตอนในการพัฒนาฟีเจอร์ใหม่

เมื่อใดก็ตามที่คุณต้องเขียนหน้าเว็บใหม่สักหน้าหนึ่ง ให้ทำตามลำดับนี้เสมอ:

```mermaid
flowchart LR
    A[1. Model/Type] --> B[2. Service]
    B --> C[3. Component TS]
    C --> D[4. Component HTML]
    D --> E[5. Routing]
```

1. **Step 1 (Model):** กำหนดว่าข้อมูลหน้าตานี้มีฟิลด์อะไรบ้าง -> สร้างไฟล์ใน `models/`
2. **Step 2 (Service):** เขียนคำสั่งยิง HTTP GET/POST/PUT/DELETE -> สร้างหรือเพิ่มใน `services/`
3. **Step 3 (Component TS):** สร้างตัวแปรเก็บ State (`data`, `isLoading`, `errorMessage`) และเรียกใช้ Service
4. **Step 4 (Component HTML):** วาดหน้าตา ผูกค่าด้วย `[(ngModel)]`, `(click)` และดักแสดงผลด้วย `@if`, `@for`
5. **Step 5 (Routing):** เอาหน้านั้นไปผูกใน `app.routes.ts` เพื่อให้เปิดผ่าน URL ได้

ทำตาม 5 ขั้นตอนนี้ คุณจะสามารถสร้างระบบอะไรก็ได้ในโลกของ Angular ครับ! 🚀
