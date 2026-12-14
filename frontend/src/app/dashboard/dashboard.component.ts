import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService, CampaignStats } from '../api.service';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    @if (wakingUp) {
      <div class="banner info">Server is waking up, this can take a minute...</div>
    }
    @if (error) {
      <div class="banner error">{{ error }}</div>
    }

    <section class="cards">
      <div class="card">
        <div class="card-label">Total Clicks</div>
        <div class="card-value">{{ totalClicks }}</div>
      </div>
      <div class="card">
        <div class="card-label">Total Conversions</div>
        <div class="card-value">{{ totalConversions }}</div>
      </div>
      <div class="card">
        <div class="card-label">Conversion Rate</div>
        <div class="card-value">{{ overallRate }}%</div>
      </div>
    </section>

    <section class="panel">
      <h2>Create Campaign</h2>
      <form (ngSubmit)="create()" class="form-row">
        <input
          type="text"
          [(ngModel)]="name"
          name="name"
          placeholder="Campaign name (e.g. Spring Promo)"
          maxlength="100"
          required
        />
        <input
          type="url"
          [(ngModel)]="destinationUrl"
          name="destinationUrl"
          placeholder="Destination URL (demo shop)"
          maxlength="500"
          required
        />
        <button type="submit" [disabled]="creating">
          {{ creating ? 'Creating...' : 'Create' }}
        </button>
      </form>
    </section>

    <section class="panel">
      <h2>Campaigns</h2>

      @if (loading) {
        <div class="empty-state">Loading campaigns...</div>
      } @else if (campaigns.length === 0) {
        <div class="empty-state">No campaigns yet. Create one above to get a tracking link.</div>
      } @else {
        <div class="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Name</th>
                <th>Tracking Link</th>
                <th>Clicks</th>
                <th>Conversions</th>
                <th>Rate</th>
              </tr>
            </thead>
            <tbody>
              @for (c of campaigns; track c.id) {
                <tr>
                  <td>{{ c.name }}</td>
                  <td>
                    <a [href]="api.trackingUrl(c.code)" target="_blank" rel="noopener">
                      /t/{{ c.code }}
                    </a>
                    <button
                      type="button"
                      class="secondary"
                      style="margin-left: 0.5rem;"
                      (click)="copyLink(c.code)"
                    >
                      {{ copiedCode === c.code ? 'Copied' : 'Copy' }}
                    </button>
                  </td>
                  <td>{{ c.clicks }}</td>
                  <td>{{ c.conversions }}</td>
                  <td>{{ c.conversionRate }}%</td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      }
    </section>
  `
})
export class DashboardComponent implements OnInit {
  campaigns: CampaignStats[] = [];
  loading = true;
  wakingUp = false;
  creating = false;
  error = '';
  copiedCode = '';

  name = '';
  destinationUrl = typeof window !== 'undefined' ? `${window.location.origin}/shop` : 'http://localhost:4200/shop';

  constructor(public api: ApiService) {}

  ngOnInit(): void {
    this.loadCampaigns();
  }

  get totalClicks(): number {
    return this.campaigns.reduce((sum, c) => sum + c.clicks, 0);
  }

  get totalConversions(): number {
    return this.campaigns.reduce((sum, c) => sum + c.conversions, 0);
  }

  get overallRate(): string {
    if (this.totalClicks === 0) return '0';
    return ((this.totalConversions * 100) / this.totalClicks).toFixed(1);
  }

  loadCampaigns(): void {
    this.loading = true;
    this.error = '';
    const timer = setTimeout(() => {
      if (this.loading) this.wakingUp = true;
    }, 3000);

    this.api.getCampaigns().subscribe({
      next: (data) => {
        clearTimeout(timer);
        this.campaigns = data;
        this.loading = false;
        this.wakingUp = false;
      },
      error: (err) => {
        clearTimeout(timer);
        this.loading = false;
        this.wakingUp = false;
        this.error = err?.error?.error || 'Failed to load campaigns. Please try again.';
      }
    });
  }

  create(): void {
    if (!this.name.trim() || !this.destinationUrl.trim()) return;
    this.creating = true;
    this.error = '';

    this.api.createCampaign(this.name.trim(), this.destinationUrl.trim()).subscribe({
      next: () => {
        this.name = '';
        this.creating = false;
        this.loadCampaigns();
      },
      error: (err) => {
        this.creating = false;
        this.error = err?.error?.error || 'Could not create campaign.';
      }
    });
  }

  copyLink(code: string): void {
    const url = this.api.trackingUrl(code);
    navigator.clipboard.writeText(url).then(() => {
      this.copiedCode = code;
      setTimeout(() => {
        if (this.copiedCode === code) this.copiedCode = '';
      }, 2000);
    });
  }
}
