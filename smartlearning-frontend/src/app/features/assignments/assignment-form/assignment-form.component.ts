import { Component, OnInit, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AssignmentService } from '../../../core/services/assignment.service';
import { CourseService } from '../../../core/services/course.service';
import { ToastService } from '../../../core/services/toast.service';
import { CourseResponse } from '../../../core/models/models';

@Component({
  selector: 'app-assignment-form',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './assignment-form.component.html'
})
export class AssignmentFormComponent implements OnInit {
  private fb = inject(FormBuilder);
  isEdit = false;
  loading = false;
  saving = false;
  submitted = false;
  courses: CourseResponse[] = [];

  private assignmentId: string | null = null;
  private courseId: string | null = null;

  form = this.fb.nonNullable.group({
    courseId: ['', Validators.required],
    title: ['', Validators.required],
    description: [''],
    dueDate: ['', Validators.required],
    published: [true]
  });

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private assignmentService: AssignmentService,
    private courseService: CourseService,
    private toast: ToastService
  ) {}

  ngOnInit(): void {
    this.assignmentId = this.route.snapshot.paramMap.get('id');
    this.isEdit = !!this.assignmentId;

    if (this.isEdit) {
      this.loading = true;
      this.assignmentService.getAssignment(this.assignmentId!).subscribe({
        next: (a) => {
          this.courseId = a.courseId;
          this.form.patchValue({
            courseId: a.courseId,
            title: a.title,
            description: a.description,
            dueDate: this.toLocalInput(a.dueDate),
            published: a.published
          });
          this.form.controls.courseId.disable();
          this.loading = false;
        },
        error: () => (this.loading = false)
      });
    } else {
      this.courseService.getAllCourses().subscribe({
        next: (res) => (this.courses = res)
      });

      const courseIdParam = this.route.snapshot.queryParamMap.get('courseId');
      if (courseIdParam) {
        this.courseId = courseIdParam;
        this.form.patchValue({ courseId: courseIdParam });
      }
    }
  }

  private toLocalInput(iso: string): string {
    // Convert an ISO datetime to the value <input type="datetime-local"> expects.
    const d = new Date(iso);
    const pad = (n: number) => n.toString().padStart(2, '0');
    return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}`;
  }

  submit() {
    this.submitted = true;

    if (this.form.invalid) {
      return;
    }

    this.saving = true;
    const value = this.form.getRawValue();
    const dueDateIso = new Date(value.dueDate).toISOString();

    if (this.isEdit) {
      this.assignmentService
        .updateAssignment(this.assignmentId!, {
          title: value.title,
          description: value.description,
          dueDate: dueDateIso,
          published: value.published
        })
        .subscribe({
          next: (res) => {
            this.saving = false;
            this.toast.success('Assignment updated.');
            this.router.navigate(['/courses', res.courseId]);
          },
          error: () => (this.saving = false)
        });
    } else {
      this.assignmentService
        .createAssignment({
          courseId: value.courseId,
          title: value.title,
          description: value.description,
          dueDate: dueDateIso,
          published: value.published
        })
        .subscribe({
          next: (res) => {
            this.saving = false;
            this.toast.success('Assignment created.');
            this.router.navigate(['/courses', res.courseId]);
          },
          error: () => (this.saving = false)
        });
    }
  }
}
