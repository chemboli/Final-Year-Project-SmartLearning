import { Component, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { UserService } from '../../../core/services/user.service';
import { AuthService } from '../../../core/services/auth.service';
import { ToastService } from '../../../core/services/toast.service';
import { ConfirmService } from '../../../shared/components/confirm-dialog/confirm.service';
import { UserResponse } from '../../../core/models/models';

@Component({
  selector: 'app-user-list',
  standalone: true,
  imports: [FormsModule, RouterLink],
  templateUrl: './user-list.component.html'
})
export class UserListComponent implements OnInit {
  users = signal<UserResponse[]>([]);
  loading = false;
  searchTerm = '';
  roleFilter = '';

  constructor(
    private userService: UserService,
    public auth: AuthService,
    private toast: ToastService,
    private confirmService: ConfirmService
  ) {}

  ngOnInit(): void {
    this.loading = true;
    this.userService.getAllUsers().subscribe({
      next: (res) => {
        this.users.set(res);
        this.loading = false;
      },
      error: () => (this.loading = false)
    });
  }

  filteredUsers() {
    const term = this.searchTerm.trim().toLowerCase();

    return this.users().filter((u) => {
      const matchesTerm =
        !term ||
        u.email.toLowerCase().includes(term) ||
        `${u.firstName} ${u.lastName}`.toLowerCase().includes(term);

      const matchesRole = !this.roleFilter || u.role === this.roleFilter;

      return matchesTerm && matchesRole;
    });
  }

  async deleteUser(u: UserResponse) {
    const ok = await this.confirmService.ask(
      `Delete ${u.firstName} ${u.lastName}'s account? This cannot be undone.`,
      'Delete user',
      'Delete'
    );

    if (!ok) return;

    this.userService.deleteUser(u.id).subscribe({
      next: () => {
        this.users.update((list) => list.filter((x) => x.id !== u.id));
        this.toast.success('User deleted.');
      }
    });
  }
}
