export interface AuditLog {
  id: number;
  userId: number;
  username: string;
  action: string;
  entityType: string;
  entityId: number;
  oldValue?: string;
  newValue?: string;
  details?: string;
  ipAddress?: string;
  userAgent?: string;
  createdAt: string;
}