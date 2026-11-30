import { Component } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';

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
  })

  onLogin() {
    console.log('Login data:', this.data.value);
  }
}
