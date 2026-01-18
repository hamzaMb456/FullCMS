import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, BehaviorSubject, timeout } from 'rxjs';
import { Category } from '../models/category.model';
import { environment } from '../../environments/environment';

// Service to handle category data operations
@Injectable({
  providedIn: 'root'
})
export class CategoryService {
  private categoriesSubject = new BehaviorSubject<Category[]>([]);
  public categories$ = this.categoriesSubject.asObservable();

  constructor(private http: HttpClient) {
    // Initialize with empty array to ensure consistent behavior
    this.categoriesSubject.next([]);
  }

  // Load all categories
  loadCategories(): void {
    this.getCategories().pipe(
      timeout(3000)
    ).subscribe({
      next: (categories) => {
        this.categoriesSubject.next(categories);
      },
      error: (err) => {
        console.error('Failed to load categories:', err);
        this.categoriesSubject.next([]);
      }
    });
  }

  // Get all categories from API
  getCategories(): Observable<Category[]> {
    return this.http.get<Category[]>(`${environment.apiBaseUrl}/categories`);
  }

  // Get single category by ID
  getCategoryById(id: number): Observable<Category> {
    return this.http.get<Category>(`${environment.apiBaseUrl}/categories/${id}`);
  }

  // Create new category
  createCategory(category: Omit<Category, 'id' | 'created_at' | 'last_modified'>): Observable<Category> {
    return this.http.post<Category>(`${environment.apiBaseUrl}/categories`, category);
  }

  // Update category
  updateCategory(id: number, category: Partial<Category>): Observable<Category> {
    return this.http.put<Category>(`${environment.apiBaseUrl}/categories/${id}`, category);
  }

  // Delete category
  deleteCategory(id: number): Observable<void> {
    return this.http.delete<void>(`${environment.apiBaseUrl}/categories/${id}`);
  }

  // Add category to local state
  addCategoryToState(category: Category): void {
    const currentCategories = this.categoriesSubject.value;
    this.categoriesSubject.next([...currentCategories, category]);
  }

  // Update category in local state
  updateCategoryInState(id: number, category: Partial<Category>): void {
    const currentCategories = this.categoriesSubject.value;
    const updatedCategories = currentCategories.map(c =>
      c.id === id ? { ...c, ...category, last_modified: new Date() } : c
    );
    this.categoriesSubject.next(updatedCategories);
  }

  // Remove category from local state
  removeCategoryFromState(id: number): void {
    const currentCategories = this.categoriesSubject.value;
    this.categoriesSubject.next(currentCategories.filter(c => c.id !== id));
  }
}
