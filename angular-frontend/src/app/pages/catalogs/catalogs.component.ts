import { Component, OnInit } from '@angular/core';
import { ApiService } from '../../core/api.service';

@Component({
  selector: 'app-catalogs',
  templateUrl: './catalogs.component.html',
  styleUrls: ['./catalogs.component.css']
})
export class CatalogsComponent implements OnInit {
  catalogs: any[] = [];
  loading = true;
  error = '';

  constructor(private api: ApiService) {}

  ngOnInit() {
    this.api.getCatalogs().subscribe({
      next: data => {
        this.loading = false;
        if (Array.isArray(data)) {
          this.catalogs = data.flatMap(item => Array.isArray(item) ? item : [item]);
        } else if (data && Array.isArray((data as any).catalogs)) {
          this.catalogs = (data as any).catalogs;
        } else {
          this.catalogs = Array.isArray(data) ? data : [data];
        }
      },
      error: err => {
        this.loading = false;
        this.error = err?.error?.message || 'Unable to load catalogs. Please retry later.';
      }
    });
  }
}
