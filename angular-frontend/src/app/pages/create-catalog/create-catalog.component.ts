import { Component } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { ApiService } from '../../core/api.service';

@Component({
  selector: 'app-create-catalog',
  templateUrl: './create-catalog.component.html',
  styleUrls: ['./create-catalog.component.css']
})
export class CreateCatalogComponent {
  isLoading = false;
  message = '';

  catalogForm = this.fb.group({
    catalogTitle: ['', Validators.required],
    imageUrl: ['', Validators.required],
    sku: ['', Validators.required],
    priceUnit: [0, [Validators.required, Validators.min(0.01)]],
    quantity: [1, [Validators.required, Validators.min(1)]],
    categoryId: ['']
  });

  constructor(private fb: FormBuilder, private api: ApiService, private router: Router) {}

  onSubmit() {
    if (this.catalogForm.invalid) {
      return;
    }

    this.isLoading = true;
    this.message = '';

    const value = this.catalogForm.value;
    const payload: any = {
      catalogTitle: value.catalogTitle,
      imageUrl: value.imageUrl,
      sku: value.sku,
      priceUnit: Number(value.priceUnit),
      quantity: Number(value.quantity)
    };

    if (value.categoryId) {
      payload.categoryDto = { categoryId: Number(value.categoryId) };
    }

    this.api.createCatalog(payload).subscribe({
      next: () => {
        this.isLoading = false;
        this.router.navigate(['/catalogs']);
      },
      error: err => {
        this.isLoading = false;
        this.message = err?.error?.message || 'Unable to create the catalog item. Please retry.';
      }
    });
  }
}
