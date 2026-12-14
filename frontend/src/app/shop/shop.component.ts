import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { ApiService } from '../api.service';

@Component({
  selector: 'app-shop',
  standalone: true,
  imports: [CommonModule, RouterLink],
  template: `
    <div class="panel shop-box">
      <h2>TrackLite Demo Shop</h2>
      <p>Sample product page for testing conversion tracking.</p>
      <div class="price">$29.00</div>

      @if (message) {
        <div class="banner" [class.success]="status === 'success'" [class.error]="status === 'error'" [class.info]="status === 'info'">
          {{ message }}
        </div>
      }

      <button (click)="buy()" [disabled]="submitting || !clickId">
        {{ submitting ? 'Processing...' : 'Buy Now' }}
      </button>

      @if (!clickId) {
        <p style="margin-top: 1rem; font-size: 0.85rem;">
          No <code>click_id</code> in URL. Visit this page via a campaign tracking link to record a conversion.
        </p>
      }

      <div style="margin-top: 1.5rem;">
        <a routerLink="/">Back to Dashboard</a>
      </div>
    </div>
  `
})
export class ShopComponent implements OnInit {
  clickId = '';
  submitting = false;
  message = '';
  status: 'success' | 'error' | 'info' = 'info';

  constructor(private route: ActivatedRoute, private api: ApiService) {}

  ngOnInit(): void {
    this.clickId = this.route.snapshot.queryParamMap.get('click_id') || '';
  }

  buy(): void {
    if (!this.clickId) return;
    this.submitting = true;
    this.message = '';

    this.api.recordConversion(this.clickId).subscribe({
      next: () => {
        this.submitting = false;
        this.status = 'success';
        this.message = 'Purchase recorded! Conversion counted.';
      },
      error: (err) => {
        this.submitting = false;
        if (err.status === 409) {
          this.status = 'info';
          this.message = 'Conversion already recorded for this click.';
        } else {
          this.status = 'error';
          this.message = err?.error?.error || 'Failed to record conversion.';
        }
      }
    });
  }
}
