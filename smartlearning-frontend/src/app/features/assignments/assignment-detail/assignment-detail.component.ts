import { Component, OnInit, inject } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AssignmentService } from '../../../core/services/assignment.service';
import { SubmissionService } from '../../../core/services/submission.service';
import { AuthService } from '../../../core/services/auth.service';
import { ToastService } from '../../../core/services/toast.service';
import { ConfirmService } from '../../../shared/components/confirm-dialog/confirm.service';
import { AssignmentResponse, SubmissionResponse } from '../../../core/models/models';

@Component({
  selector: 'app-assignment-detail',
  standalone: true,
  imports: [RouterLink, DatePipe, ReactiveFormsModule],
  templateUrl: './assignment-detail.component.html'
})
export class AssignmentDetailComponent implements OnInit {
  private fb = inject(FormBuilder);

  assignment: AssignmentResponse | null = null;
  mySubmissions: SubmissionResponse[] = [];
  submissions: SubmissionResponse[] = [];

  loading = false;
  mySubmissionsLoading = false;
  submissionsLoading = false;
  uploading = false;
  submitted = false;
  selectedFile: File | null = null;

  form = this.fb.nonNullable.group({
    comment: ['']
  });

  private assignmentId!: string;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private assignmentService: AssignmentService,
    private submissionService: SubmissionService,
    public auth: AuthService,
    private toast: ToastService,
    private confirmService: ConfirmService
  ) {}

  ngOnInit(): void {
    this.assignmentId = this.route.snapshot.paramMap.get('id')!;
    this.loadAssignment();

    if (this.auth.hasAnyRole('STUDENT')) {
      this.loadMySubmissions();
    }

    if (this.auth.hasAnyRole('LECTURER', 'ADMIN', 'MASTER')) {
      this.loadSubmissions();
    }
  }

  loadAssignment() {
    this.loading = true;
    this.assignmentService.getAssignment(this.assignmentId).subscribe({
      next: (res) => {
        this.assignment = res;
        this.loading = false;
      },
      error: () => (this.loading = false)
    });
  }

  loadMySubmissions() {
    this.mySubmissionsLoading = true;
    this.submissionService.getMySubmissions(this.assignmentId).subscribe({
      next: (res) => {
        this.mySubmissions = res;
        this.mySubmissionsLoading = false;
      },
      error: () => (this.mySubmissionsLoading = false)
    });
  }

  loadSubmissions() {
    this.submissionsLoading = true;
    this.submissionService.getAssignmentSubmissions(this.assignmentId).subscribe({
      next: (res) => {
        this.submissions = res;
        this.submissionsLoading = false;
      },
      error: () => (this.submissionsLoading = false)
    });
  }

  onFileSelected(event: Event) {
    const input = event.target as HTMLInputElement;
    this.selectedFile = input.files?.[0] ?? null;
  }

  submitWork() {
    this.submitted = true;

    if (!this.selectedFile) {
      return;
    }

    this.uploading = true;
    const value = this.form.getRawValue();

    this.submissionService
      .submit(this.selectedFile, {
        assignmentId: this.assignmentId,
        comment: value.comment || undefined
      })
      .subscribe({
        next: () => {
          this.uploading = false;
          this.submitted = false;
          this.selectedFile = null;
          this.form.reset();
          this.toast.success('Submission uploaded.');
          this.loadMySubmissions();
          this.loadAssignment();
        },
        error: () => (this.uploading = false)
      });
  }

  markReviewed(s: SubmissionResponse) {
    this.submissionService.markReviewed(s.id).subscribe({
      next: (updated) => {
        this.submissions = this.submissions.map((x) => (x.id === updated.id ? updated : x));
        this.toast.success(`Marked ${s.studentName}'s submission as reviewed.`);
      }
    });
  }

  async deleteAssignment() {
    const ok = await this.confirmService.ask(
      `Delete "${this.assignment?.title}"? Student submissions will remain in storage but the assignment will no longer be visible.`,
      'Delete assignment',
      'Delete'
    );

    if (!ok) return;

    this.assignmentService.deleteAssignment(this.assignmentId).subscribe({
      next: () => {
        this.toast.success('Assignment deleted.');
        this.router.navigate(['/courses', this.assignment?.courseId]);
      }
    });
  }
}
