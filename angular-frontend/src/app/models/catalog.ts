import { Category } from './category';

export interface Catalog {
  catalogId?: number;
  catalogTitle: string;
  imageUrl?: string;
  sku?: string;
  priceUnit: number;
  quantity: number;
  category?: Category;
}
