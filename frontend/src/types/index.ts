export interface LoginRequest {
  email: string;
  password: string;
}

export interface LoginResponse {
  token: string;
  employee: EmployeeInfo;
}

export interface EmployeeInfo {
  id: number;
  name: string;
  email: string;
  role: Role;
  companyId: number;
  companyName: string;
}

export type Role = 'SUPER_ADMIN' | 'COMPANY_ADMIN' | 'MANAGER' | 'EMPLOYEE';
export type ApplicationType = 'LEAVE' | 'OVERTIME';
export type ApplicationStatus = 'PENDING' | 'APPROVED' | 'REJECTED';
export type LeaveCategory = 'ANNUAL' | 'HALF_DAY' | 'SPECIAL';

export interface AttendanceResponse {
  id: number;
  workDate: string;
  clockIn: string | null;
  clockOut: string | null;
  workingMinutes: number | null;
  modified: boolean;
}

export interface ApplicationResponse {
  id: number;
  employeeName: string;
  type: ApplicationType;
  status: ApplicationStatus;
  targetDate: string;
  leaveTypeName: string | null;
  overtimeMinutes: number | null;
  reason: string | null;
  rejectionReason: string | null;
  createdAt: string;
  approvedAt: string | null;
}

export interface LeaveBalanceResponse {
  leaveTypeName: string;
  fiscalYear: number;
  grantedDays: number;
  usedDays: number;
  remainingDays: number;
}

export interface MonthlyReportResponse {
  employeeName: string;
  yearMonth: string;
  workingDays: number;
  totalWorkingHours: number;
  overtimeHours: number;
  leaveDaysTaken: number;
}

export interface DashboardResponse {
  attendanceRate: number;
  avgOvertimeHours: number;
  leaveUsageRate: number;
  alerts: AlertItem[];
  overtimeTrend: TrendItem[];
}

export interface AlertItem {
  type: string;
  employeeName: string;
  message: string;
}

export interface TrendItem {
  yearMonth: string;
  value: number;
}

export interface CompanyResponse {
  id: number;
  name: string;
  coreTimeStart: string | null;
  coreTimeEnd: string | null;
  standardWorkingHours: number;
  breakHours: number;
}

export interface ErrorResponse {
  error: string;
  message: string;
  timestamp: string;
}

export interface PagedResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  page: number;
  size: number;
}
