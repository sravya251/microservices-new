import { Component } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../core/auth.service';

@Component({
  selector: 'app-register',
  templateUrl: './register.component.html',
  styleUrls: ['./register.component.css']
})
export class RegisterComponent {
  avatarFile: File | null = null;
  message = '';
  isLoading = false;

  registerForm = this.fb.group({
    fullname: ['', [Validators.required, Validators.minLength(6)]],
    username: ['', [Validators.required, Validators.minLength(6)]],
    password: ['', [Validators.required, Validators.minLength(8)]],
    email: ['', [Validators.email]],
    gender: [''],
    phone: [''],
    role: ['USER']
  });

  constructor(private fb: FormBuilder, private auth: AuthService, private router: Router) {}

  onFileChange(event: any) {
    const file = event.target.files?.[0];
    this.avatarFile = file || null;
  }

  onSubmit() {
    if (this.registerForm.invalid) {
      return;
    }

    this.isLoading = true;
    this.message = '';

    const formData = new FormData();
    Object.entries(this.registerForm.value).forEach(([key, value]) => {
      if (value !== null && value !== undefined) {
        formData.append(key, value.toString());
      }
    });

    if (this.avatarFile) {
      formData.append('avatar', this.avatarFile);
    }

    this.auth.register(formData).subscribe({
      next: () => {
        this.isLoading = false;
        this.router.navigate(['/login']);
      },
      error: err => {
        this.isLoading = false;
        this.message = err?.error?.message || 'Registration failed. Please check your input.';
      }
    });
  }
}
