import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, BehaviorSubject, timeout } from 'rxjs';
import { Product } from '../models/product.model';
import { environment } from '../../environments/environment';

// Service to handle product data operations
@Injectable({
  providedIn: 'root'
})
export class ProductService {
  private productsSubject = new BehaviorSubject<Product[]>([]);
  public products$ = this.productsSubject.asObservable();

  constructor(private http: HttpClient) {
    // Initialize with empty array to ensure consistent behavior
    this.productsSubject.next([]);
  }

  // Load all products
  loadProducts(): void {
    this.getProducts().pipe(
      timeout(3000)
    ).subscribe({
      next: (products) => {
        this.productsSubject.next(products);
      },
      error: (err) => {
        console.error('Failed to load products:', err);
        this.productsSubject.next([]);
      }
    });
  }

  // Get all products from API
  getProducts(): Observable<Product[]> {
    return this.http.get<Product[]>(`${environment.apiBaseUrl}/products`);
  }

  // Get products by category
  getProductsByCategory(categoryId: number): Observable<Product[]> {
    return this.http.get<Product[]>(`${environment.apiBaseUrl}/products/category/${categoryId}`);
  }

  // Get single product by ID
  getProductById(id: number): Observable<Product> {
    return this.http.get<Product>(`${environment.apiBaseUrl}/products/${id}`);
  }

  // Create new product
  createProduct(product: Omit<Product, 'id' | 'created_at' | 'last_modified'>): Observable<Product> {
    return this.http.post<Product>(`${environment.apiBaseUrl}/products`, product);
  }

  // Update product
  updateProduct(id: number, product: Partial<Product>): Observable<Product> {
    return this.http.put<Product>(`${environment.apiBaseUrl}/products/${id}`, product);
  }

  // Delete product
  deleteProduct(id: number): Observable<void> {
    return this.http.delete<void>(`${environment.apiBaseUrl}/products/${id}`);
  }

  // Add product to local state
  addProductToState(product: Product): void {
    const currentProducts = this.productsSubject.value;
    this.productsSubject.next([...currentProducts, product]);
  }

  // Update product in local state
  updateProductInState(id: number, product: Partial<Product>): void {
    const currentProducts = this.productsSubject.value;
    const updatedProducts = currentProducts.map(p =>
      p.id === id ? { ...p, ...product, last_modified: new Date() } : p
    );
    this.productsSubject.next(updatedProducts);
  }

  // Remove product from local state
  removeProductFromState(id: number): void {
    const currentProducts = this.productsSubject.value;
    this.productsSubject.next(currentProducts.filter(p => p.id !== id));
  }
}
