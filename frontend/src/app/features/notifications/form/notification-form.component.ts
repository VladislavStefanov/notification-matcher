import { Component, OnInit } from '@angular/core';
import {
  FormArray,
  FormBuilder,
  FormGroup,
  Validators,
} from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { MatSnackBar } from '@angular/material/snack-bar';
import { NotificationApiService } from '../../../core/notification-api.service';
import { NotificationRequest, NotificationStatus } from '../../../core/notification.model';

@Component({
  selector: 'app-notification-form',
  templateUrl: './notification-form.component.html',
  styleUrls: ['./notification-form.component.scss'],
})
export class NotificationFormComponent implements OnInit {
  form!: FormGroup;
  editId: string | null = null;
  loading = false;
  saving = false;
  statuses: NotificationStatus[] = ['ACTIVE', 'INACTIVE', 'DRAFT'];

  imagePreviewUrl: string | null = null;
  selectedFile: File | null = null;
  existingImageUrl: string | null = null;

  constructor(
    private fb: FormBuilder,
    private api: NotificationApiService,
    private route: ActivatedRoute,
    private router: Router,
    private snackBar: MatSnackBar
  ) {}

  ngOnInit(): void {
    this.form = this.fb.group({
      title: ['', Validators.required],
      body: ['', Validators.required],
      status: ['DRAFT' as NotificationStatus, Validators.required],
      startTime: [null],
      endTime: [null],
      targetingRules: [null],
      links: this.fb.array([]),
      removeImage: [false],
    });

    this.editId = this.route.snapshot.paramMap.get('id');
    if (this.editId) {
      this.loading = true;
      this.api.findById(this.editId).subscribe({
        next: (n) => {
          this.form.patchValue({
            title: n.title,
            body: n.body,
            status: n.status,
            startTime: n.startTime ? this.toDatetimeLocal(n.startTime) : null,
            endTime: n.endTime ? this.toDatetimeLocal(n.endTime) : null,
            targetingRules: n.targetingRules ?? null,
          });
          n.links.forEach((l) => this.addLink(l.label, l.url));
          this.existingImageUrl = n.imageUrl;
          this.loading = false;
        },
        error: () => {
          this.snackBar.open('Failed to load notification', 'Close', { duration: 4000 });
          this.router.navigate(['/notifications']);
        },
      });
    }
  }

  get links(): FormArray {
    return this.form.get('links') as FormArray;
  }

  addLink(label = '', url = ''): void {
    this.links.push(
      this.fb.group({
        label: [label, Validators.required],
        url: [url, [Validators.required, Validators.maxLength(2048)]],
      })
    );
  }

  removeLink(index: number): void {
    this.links.removeAt(index);
  }

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    if (!file) return;
    this.selectedFile = file;
    this.form.get('removeImage')!.setValue(false);
    const reader = new FileReader();
    reader.onload = () => (this.imagePreviewUrl = reader.result as string);
    reader.readAsDataURL(file);
  }

  onRemoveImageChange(checked: boolean): void {
    if (checked) {
      this.selectedFile = null;
      this.imagePreviewUrl = null;
    }
  }

  clearSelectedFile(): void {
    this.selectedFile = null;
    this.imagePreviewUrl = null;
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const raw = this.form.value;
    const request: NotificationRequest = {
      title: raw.title,
      body: raw.body,
      status: raw.status,
      targetingRules: raw.targetingRules || null,
      startTime: raw.startTime ? this.toIso(raw.startTime) : null,
      endTime: raw.endTime ? this.toIso(raw.endTime) : null,
      links: raw.links,
    };

    this.saving = true;
    const obs = this.editId
      ? this.api.update(this.editId, request, this.selectedFile ?? undefined, raw.removeImage)
      : this.api.create(request, this.selectedFile ?? undefined);

    obs.subscribe({
      next: () => {
        this.snackBar.open(
          this.editId ? 'Notification updated' : 'Notification created',
          'Close',
          { duration: 3000 }
        );
        this.router.navigate(['/notifications']);
      },
      error: (err) => {
        const msg = err?.error?.message ?? 'Failed to save notification';
        this.snackBar.open(msg, 'Close', { duration: 5000 });
        this.saving = false;
      },
    });
  }

  cancel(): void {
    this.router.navigate(['/notifications']);
  }

  get isEdit(): boolean {
    return !!this.editId;
  }

  private toDatetimeLocal(iso: string): string {
    // Strips seconds & timezone for datetime-local input
    return iso.substring(0, 16);
  }

  private toIso(datetimeLocal: string): string {
    return new Date(datetimeLocal).toISOString().substring(0, 19);
  }
}
