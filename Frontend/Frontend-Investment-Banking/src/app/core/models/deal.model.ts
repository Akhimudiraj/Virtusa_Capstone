export interface Deal {
  id: number;
  dealId: string;
  clientName: string;
  dealType: DealType;
  sector: string;
  subSector?: string;
  dealValue: number;
  currency: string;
  currentStage: DealStage;
  probability: number;
  summary: string;
  expectedCloseDate?: string;
  createdById: number;
  createdByName: string;
  assignedToId?: number;
  assignedToName?: string;
  tags: string[];
  teamMemberIds: number[];
  notesCount: number;
  contactsCount: number;
  createdAt: string;
  updatedAt: string;
  isArchived?: boolean;
}

export type DealType = 'M_AND_A' | 'EQUITY_FINANCING' | 'DEBT_OFFERING' | 'IPO_MANDATE';
export type DealStage = 'PROSPECT' | 'UNDER_EVALUATION' | 'TERM_SHEET_SUBMITTED' | 'CLOSED' | 'LOST';

export interface CreateDealRequest {
  clientName: string;
  dealType: DealType;
  sector: string;
  subSector?: string;
  dealValue?: number;
  currency?: string;
  probability?: number;
  summary: string;
  expectedCloseDate?: string;
  assignedToId?: number;
  tags: string[];
  teamMemberIds: number[];
}

export interface UpdateDealRequest {
  clientName?: string;
  dealType?: DealType;
  sector?: string;
  subSector?: string;
  dealValue?: number;
  currency?: string;
  probability?: number;
  summary?: string;
  expectedCloseDate?: string;
  assignedToId?: number;
  tags?: string[];
  teamMemberIds?: number[];
}

export interface NoteRequest {
  content: string;
  noteType: NoteType;
  isPrivate?: boolean;
}

export type NoteType = 'INTERNAL' | 'CLIENT_COMMUNICATION' | 'MEETING_SUMMARY' | 'FOLLOW_UP';

export interface PipelineSummary {
  stage: DealStage;
  stageDisplayName: string;
  dealCount: number;
  totalValue: number;
}

export interface PaginatedResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number; // current page index
}

export interface DealNote {
  id: number;
  content: string;
  noteType: NoteType;
  createdById: number;
  createdByName: string;
  isPrivate: boolean;
  createdAt: string;
}