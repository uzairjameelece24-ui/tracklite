import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../environments/environment';

export interface CampaignStats {
  id: number;
  name: string;
  code: string;
  destinationUrl: string;
  clicks: number;
  conversions: number;
  conversionRate: number;
}

@Injectable({ providedIn: 'root' })
export class ApiService {
  readonly baseUrl = environment.apiUrl;

  constructor(private http: HttpClient) {}

  getCampaigns(): Observable<CampaignStats[]> {
    return this.http.get<CampaignStats[]>(`${this.baseUrl}/api/campaigns`);
  }

  createCampaign(name: string, destinationUrl: string): Observable<CampaignStats> {
    return this.http.post<CampaignStats>(`${this.baseUrl}/api/campaigns`, { name, destinationUrl });
  }

  recordConversion(clickId: string): Observable<{ status: string; clickId: string }> {
    return this.http.post<{ status: string; clickId: string }>(
      `${this.baseUrl}/api/conversions`,
      { clickId }
    );
  }

  trackingUrl(code: string): string {
    return `${this.baseUrl}/t/${code}`;
  }
}
