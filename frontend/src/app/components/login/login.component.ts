import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { AuthService } from '../../services/auth.service';

type FieldErrors = { username?: string; password?: string };

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './login.component.html',
  styleUrl: './login.component.css'
})
export class LoginComponent {
  mode: 'login' | 'register' = 'login';
  username = '';
  password = '';
  fieldErrors: FieldErrors = {};
  error = '';
  success = '';
  loading = false;

  // Reguły walidacji synchronizowane z backendem (RegisterRequest)
  readonly USERNAME_MIN = 3;
  readonly USERNAME_MAX = 30;
  readonly USERNAME_PATTERN = '^[A-Za-z0-9_.-]+$';
  readonly PASSWORD_MIN = 8;

  constructor(private authService: AuthService, private router: Router) {}

  onSubmit(): void {
    this.error = '';
    this.success = '';
    this.fieldErrors = this.validate();

    if (Object.keys(this.fieldErrors).length > 0) {
      return;
    }

    this.loading = true;

    if (this.mode === 'login') {
      this.authService.login(this.username, this.password).subscribe({
        next: () => this.router.navigate(['/products']),
        error: (err: HttpErrorResponse) => {
          this.applyServerErrors(err, 'Nieprawidłowy login lub hasło.');
          this.loading = false;
        }
      });
    } else {
      this.authService.register(this.username, this.password).subscribe({
        next: () => {
          this.success = 'Konto utworzone! Możesz się teraz zalogować.';
          this.mode = 'login';
          this.password = '';
          this.loading = false;
        },
        error: (err: HttpErrorResponse) => {
          this.applyServerErrors(err, 'Błąd rejestracji. Spróbuj ponownie.');
          this.loading = false;
        }
      });
    }
  }

  switchMode(): void {
    this.mode = this.mode === 'login' ? 'register' : 'login';
    this.error = '';
    this.success = '';
    this.fieldErrors = {};
  }

  private validate(): FieldErrors {
    const errors: FieldErrors = {};
    const u = this.username.trim();

    if (!u) {
      errors.username = 'Nazwa użytkownika jest wymagana.';
    } else if (u.length < this.USERNAME_MIN || u.length > this.USERNAME_MAX) {
      errors.username = `Nazwa użytkownika musi mieć od ${this.USERNAME_MIN} do ${this.USERNAME_MAX} znaków.`;
    } else if (!new RegExp(this.USERNAME_PATTERN).test(u)) {
      errors.username = 'Nazwa użytkownika może zawierać tylko litery, cyfry, _ . -';
    }

    if (!this.password) {
      errors.password = 'Hasło jest wymagane.';
    } else if (this.password.length < this.PASSWORD_MIN) {
      errors.password = `Hasło musi mieć co najmniej ${this.PASSWORD_MIN} znaków.`;
    }

    return errors;
  }

  private applyServerErrors(err: HttpErrorResponse, fallback: string): void {
    const body = err?.error;

    // Backend zwraca ErrorResponse { status, message, errors: ["field: msg", ...] } dla 400 walidacji
    if (Array.isArray(body?.errors) && body.errors.length > 0) {
      for (const e of body.errors as string[]) {
        const [field, ...rest] = e.split(':');
        const msg = rest.join(':').trim();
        if (field === 'username') this.fieldErrors.username = msg;
        else if (field === 'password') this.fieldErrors.password = msg;
        else this.error = (this.error ? this.error + ' ' : '') + e;
      }
      return;
    }

    // 409 username zajęty albo inny komunikat z message/error
    if (body?.message) this.error = body.message;
    else if (body?.error) this.error = body.error;
    else this.error = fallback;
  }
}
