import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DecimalPipe } from '@angular/common';
import { Router } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { Product } from '../../models/product.model';
import { ProductService } from '../../services/product.service';
import { AuthService } from '../../services/auth.service';

interface ProductForm {
  name: string;
  priceText: string;
  description: string;
}

@Component({
  selector: 'app-products',
  standalone: true,
  imports: [FormsModule, DecimalPipe],
  templateUrl: './products.component.html',
  styleUrl: './products.component.css'
})
export class ProductsComponent implements OnInit {
  products: Product[] = [];
  globalError = '';
  globalSuccess = '';
  showForm = false;

  formData: ProductForm = { name: '', priceText: '', description: '' };
  fieldErrors: { name?: string; price?: string; description?: string } = {};
  formError = '';
  formLoading = false;

  constructor(
    private productService: ProductService,
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadProducts();
  }

  loadProducts(): void {
    this.globalError = '';
    this.productService.getProducts().subscribe({
      next: data => this.products = data,
      error: () => this.globalError = 'Nie udało się załadować produktów. Sprawdź czy backend działa.'
    });
  }

  toggleForm(): void {
    this.showForm = !this.showForm;
    this.resetForm();
  }

  onAdd(): void {
    this.formError = '';
    this.fieldErrors = this.validate(this.formData);
    if (Object.keys(this.fieldErrors).length > 0) {
      return;
    }

    const payload: Product = {
      name: this.formData.name.trim(),
      price: Number(this.formData.priceText),
      description: this.formData.description.trim()
    };

    this.formLoading = true;
    this.productService.createProduct(payload).subscribe({
      next: product => {
        this.products = [...this.products, product];
        this.resetForm();
        this.showForm = false;
        this.formLoading = false;
        this.globalSuccess = `Produkt "${product.name}" został dodany.`;
        setTimeout(() => this.globalSuccess = '', 3000);
      },
      error: (err: HttpErrorResponse) => {
        this.applyServerErrors(err);
        this.formLoading = false;
      }
    });
  }

  private validate(data: ProductForm): { name?: string; price?: string; description?: string } {
    const errors: { name?: string; price?: string; description?: string } = {};

    if (!data.name.trim()) {
      errors.name = 'Nazwa produktu nie może być pusta.';
    } else if (data.name.trim().length > 255) {
      errors.name = 'Nazwa produktu nie może przekraczać 255 znaków.';
    }

    const priceTxt = data.priceText.trim();
    if (!priceTxt) {
      errors.price = 'Cena jest wymagana.';
    } else if (!/^-?\d+([.,]\d+)?$/.test(priceTxt)) {
      errors.price = 'Cena musi być liczbą (np. 99.99).';
    } else {
      const num = Number(priceTxt.replace(',', '.'));
      if (Number.isNaN(num)) {
        errors.price = 'Cena musi być liczbą (np. 99.99).';
      } else if (num < 0) {
        errors.price = 'Cena nie może być ujemna.';
      }
    }

    if (!data.description.trim()) {
      errors.description = 'Opis produktu nie może być pusty.';
    } else if (data.description.trim().length > 255) {
      errors.description = 'Opis nie może przekraczać 255 znaków.';
    }

    return errors;
  }

  private applyServerErrors(err: HttpErrorResponse): void {
    const body = err?.error;
    // Backend zwraca ErrorResponse { status, message, errors: ["field: msg", ...] }
    if (Array.isArray(body?.errors) && body.errors.length > 0) {
      for (const e of body.errors as string[]) {
        const [field, ...rest] = e.split(':');
        const msg = rest.join(':').trim();
        if (field === 'name') this.fieldErrors.name = msg;
        else if (field === 'price') this.fieldErrors.price = msg;
        else if (field === 'description') this.fieldErrors.description = msg;
        else this.formError = (this.formError ? this.formError + ' ' : '') + e;
      }
      return;
    }
    this.formError = body?.message || body?.error || 'Nie udało się dodać produktu. Spróbuj ponownie.';
  }

  private resetForm(): void {
    this.formData = { name: '', priceText: '', description: '' };
    this.fieldErrors = {};
    this.formError = '';
  }

  onDelete(id: number): void {
    if (!confirm('Na pewno usunąć ten produkt?')) return;
    this.productService.deleteProduct(id).subscribe({
      next: () => {
        this.products = this.products.filter(p => p.id !== id);
        this.globalSuccess = 'Produkt został usunięty.';
        setTimeout(() => this.globalSuccess = '', 3000);
      },
      error: () => this.globalError = 'Nie udało się usunąć produktu.'
    });
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}
