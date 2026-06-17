// Shared model interfaces — mirror backend DTOs in Final.year.project.SmartLearning.dto

export type Role = 'USER' | 'STUDENT' | 'LECTURER' | 'ADMIN' | 'MASTER';

export type NoteType = 'LECTURE_NOTE' | 'LAB' | 'ASSIGNMENT' | 'TUTORIAL' | 'PAST_EXAM';

export interface AuthResponse {
  token: string;
  email?: string;
  role?: Role;
  firstName?: string;
  lastName?: string;
  [key: string]: any;
}

export interface RegisterRequest {
  firstName: string;
  lastName: string;
  email: string;
  password: string;
  matricule?: string;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface UserResponse {
  id: string;
  firstName: string;
  lastName: string;
  email: string;
  matricule?: string;
  role: Role;
  enabled: boolean;
}

export interface UpdateUserRequest {
  firstName?: string;
  lastName?: string;
  matricule?: string;
  enabled?: boolean;
}

export interface AdminCreateUserRequest {
  firstName: string;
  lastName: string;
  email: string;
  matricule?: string;
  password: string;
  role: Role;
}

export interface ChangePasswordRequest {
  currentPassword: string;
  newPassword: string;
}

export interface CourseResponse {
  id: string;
  courseCode: string;
  title: string;
  description: string;
  creditHours: number;
  lecturerId: string;
  lecturerName: string;
  active: boolean;
}

export interface CreateCourseRequest {
  courseCode: string;
  title: string;
  description: string;
  creditHours: number;
  lecturerId: string;
}

export interface UpdateCourseRequest {
  title?: string;
  description?: string;
  creditHours?: number;
  lecturerId?: string;
  active?: boolean;
}

export interface EnrollmentResponse {
  id: string;
  studentId: string;
  studentName: string;
  courseId: string;
  courseCode: string;
  courseTitle: string;
  enrolledAt: string;
  active: boolean;
}

export interface EnrollRequest {
  courseId: string;
}

export interface NoteResponse {
  id: string;
  title: string;
  description: string;
  noteType: NoteType;
  weekNumber?: number;
  downloadUrl: string;
  courseTitle: string;
  lecturerName: string;
  uploadedAt: string;
}

export interface CreateNoteRequest {
  courseId: string;
  title: string;
  description: string;
  noteType: NoteType;
  weekNumber?: number;
  published: boolean;
}

export interface UpdateNoteRequest {
  title?: string;
  description?: string;
  noteType?: NoteType;
  weekNumber?: number;
  published?: boolean;
}

export type SubmissionStatus = 'NOT_SUBMITTED' | 'SUBMITTED' | 'REVIEWED';

export interface AssignmentResponse {
  id: string;
  title: string;
  description: string;
  dueDate: string;
  published: boolean;
  overdue: boolean;
  courseId: string;
  courseCode: string;
  courseTitle: string;
  lecturerName: string;
  createdAt: string;
  mySubmissionStatus?: SubmissionStatus;
  submissionCount?: number;
}

export interface CreateAssignmentRequest {
  courseId: string;
  title: string;
  description: string;
  dueDate: string;
  published: boolean;
}

export interface UpdateAssignmentRequest {
  title?: string;
  description?: string;
  dueDate?: string;
  published?: boolean;
}

export interface SubmissionResponse {
  id: string;
  assignmentId: string;
  assignmentTitle: string;
  studentId: string;
  studentName: string;
  fileName: string;
  downloadUrl: string;
  comment: string;
  reviewed: boolean;
  late: boolean;
  submittedAt: string;
  reviewedAt?: string;
}

export interface CreateSubmissionRequest {
  assignmentId: string;
  comment?: string;
}
