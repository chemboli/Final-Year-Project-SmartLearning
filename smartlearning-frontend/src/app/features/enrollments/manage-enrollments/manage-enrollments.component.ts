import { Component, OnInit } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { CourseService } from '../../../core/services/course.service';
import { EnrollmentService } from '../../../core/services/enrollment.service';
import { ToastService } from '../../../core/services/toast.service';
import { ConfirmService } from '../../../shared/components/confirm-dialog/confirm.service';
import { CourseResponse, EnrollmentResponse } from '../../../core/models/models';

@Component({
  selector: 'app-manage-enrollments',
  standalone: true,
  imports: [FormsModule, DatePipe],
  templateUrl: './manage-enrollments.component.html'
})
export class ManageEnrollmentsComponent implements OnInit {
  courses: CourseResponse[] = [];
  enrollments: EnrollmentResponse[] = [];
  selectedCourseId = '';
  loading = false;

  constructor(
    private courseService: CourseService,
    private enrollmentService: EnrollmentService,
    private toast: ToastService,
    private confirmService: ConfirmService
  ) {}

  ngOnInit(): void {
    this.courseService.getAllCourses().subscribe({
      next: (res) => (this.courses = res)
    });
  }

  onCourseChange() {
    if (!this.selectedCourseId) return;

    this.loading = true;
    this.enrollmentService.getEnrollmentsByCourse(this.selectedCourseId).subscribe({
      next: (res) => {
        this.enrollments = res;
        this.loading = false;
      },
      error: () => (this.loading = false)
    });
  }

  async removeEnrollment(e: EnrollmentResponse) {
    const ok = await this.confirmService.ask(
      `Remove ${e.studentName} from ${e.courseTitle}?`,
      'Remove enrollment',
      'Remove'
    );

    if (!ok) return;

    this.enrollmentService.removeEnrollment(e.id).subscribe({
      next: () => {
        this.enrollments = this.enrollments.filter((x) => x.id !== e.id);
        this.toast.success('Enrollment removed.');
      }
    });
  }
}
