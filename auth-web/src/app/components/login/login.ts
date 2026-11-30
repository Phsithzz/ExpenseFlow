import { Component } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';

@Component({
  imports: [ReactiveFormsModule],
  selector: 'app-login',
  styleUrl: './login.css',
  templateUrl: './login.html',
})
export class Login {
  data = new FormGroup({
    userId: new FormControl(""),
    password: new FormControl("")
  });

  constructor(private httpClient: HttpClient) {}

  onLogin() {
    this.httpClient.post("http://localhost:8082/api/auth/loginUser", this.data.value).subscribe({
      next: (data: any) => {
        console.log('Response:', data);
        if (data === true) {
          alert("login success");
        } else {
          alert("Wrong password or user not found");
        }
      },
      error: (err) => {
        console.error('Login error:', err);
        alert("Cannot connect to server or error occurred");
      }
    });
  }
}
