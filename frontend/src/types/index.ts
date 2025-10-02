export interface License {
  id?: number;
  type: 'CTL' | 'PRSL';
  companyName: string;
  issueDate: string;
  gpsCoordinates: string;
  email: string;
  applicationFee: number;
  licenseFee: number;
  validityPeriodYears: number;
  annualFrequencyFee: number;
  annualContribution: number;
  yearsBeforeExpiry?: number;
}

export interface User {
  username: string;
  roles: string[];
}

export interface LoginRequest {
  username: string;
  password: string;
}

export interface LoginResponse {
  token: string;
  username: string;
  roles: string[];
}

export interface CompanyLocation {
  companyName: string;
  latitude: number;
  longitude: number;
  licenseId: number;
  licenseType: string;
}

export interface ComparisonResponse {
  equal: boolean;
  differences: Record<string, [any, any]>;
}

export interface DashboardStats {
  totalLicenses: number;
  expiringSoon: number;
  ctlCount: number;
  prslCount: number;
}
