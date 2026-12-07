# Campus Cart — REST API Documentation

Base URL: `http://localhost:8080/api`  
Authentication: `Authorization: Bearer <JWT_TOKEN>`

## 1. Authentication
| Method | Endpoint | Auth | Description |
| --- | --- | --- | --- |
| `POST` | `/auth/register` | Public | Register a new student account (`STUDENT` role enforced) |
| `POST` | `/auth/login` | Public | Authenticate with email & password, returns JWT |

## 2. Students
| Method | Endpoint | Auth | Description |
| --- | --- | --- | --- |
| `GET` | `/students/me` | Student/Admin | Get current authenticated profile |
| `PUT` | `/students/me` | Student/Admin | Update permitted profile fields |

## 3. Categories & Products
| Method | Endpoint | Auth | Description |
| --- | --- | --- | --- |
| `GET` | `/categories` | Public | List all 10 categories with available product counts |
| `GET` | `/products` | Public | Search, filter (`keyword`, `categoryId`, `minPrice`, `maxPrice`, `condition`), sort, paginate |
| `GET` | `/products/featured` | Public | Featured available listings |
| `GET` | `/products/recent` | Public | Recently added listings |
| `GET` | `/products/recommended` | Public | Recommended listings |
| `GET` | `/products/my-listings` | Authenticated | Listings created by current user |
| `GET` | `/products/{id}` | Public | Product details with seller metadata and images |
| `POST` | `/products` | Authenticated | Create listing (`multipart/form-data`: `product` JSON + `images`) |
| `PUT` | `/products/{id}` | Owner | Update own listing |
| `PATCH` | `/products/{id}/sold` | Owner | Mark own listing as `SOLD` |
| `DELETE` | `/products/{id}` | Owner | Soft-remove own listing |

## 4. Wishlist
| Method | Endpoint | Auth | Description |
| --- | --- | --- | --- |
| `GET` | `/wishlist` | Authenticated | List saved products |
| `POST` | `/wishlist/{productId}` | Authenticated | Add product to wishlist (prevents duplicates) |
| `DELETE` | `/wishlist/{productId}` | Authenticated | Remove product from wishlist |

## 5. Buyer-Seller Chat
| Method | Endpoint | Auth | Description |
| --- | --- | --- | --- |
| `GET` | `/conversations` | Participant | List user's conversations with unread counts |
| `POST` | `/conversations` | Authenticated | Start or fetch conversation for a product |
| `GET` | `/conversations/{id}/messages` | Participant | Fetch message history and mark incoming messages read |
| `POST` | `/conversations/{id}/messages` | Participant | Send a new message |

## 6. Purchase Requests, Meetups & Transactions
| Method | Endpoint | Auth | Description |
| --- | --- | --- | --- |
| `POST` | `/purchase-requests` | Authenticated | Submit purchase request for an available product |
| `GET` | `/purchase-requests?type=sent|received` | Authenticated | List sent or incoming purchase requests |
| `PUT` | `/purchase-requests/{id}/accept` | Seller | Accept request, reserve product, create transaction |
| `PUT` | `/purchase-requests/{id}/reject` | Seller | Reject pending request |
| `PUT` | `/purchase-requests/{id}/cancel` | Buyer/Seller | Cancel request (releases reservation if accepted) |
| `POST` | `/meetups` | Buyer/Seller | Propose or reschedule campus meetup |
| `GET` | `/meetups` | Participant | List user's meetups |
| `PUT` | `/meetups/{id}/confirm` | Buyer/Seller | Confirm meetup |
| `GET` | `/transactions` | Participant | List user's transactions |
| `PUT` | `/transactions/{id}/confirm` | Buyer/Seller | Confirm handover; marks `COMPLETED` & `SOLD` when both confirm |

## 7. Reports & Admin
| Method | Endpoint | Auth | Description |
| --- | --- | --- | --- |
| `POST` | `/reports` | Authenticated | Report a listing |
| `GET` | `/admin/dashboard` | `ROLE_ADMIN` | Platform summary counts |
| `GET` | `/admin/students` | `ROLE_ADMIN` | List all accounts |
| `PUT` | `/admin/students/{id}/disable` | `ROLE_ADMIN` | Disable a student account |
| `PUT` | `/admin/students/{id}/enable` | `ROLE_ADMIN` | Re-enable a student account |
| `GET` | `/admin/products` | `ROLE_ADMIN` | List all listings |
| `DELETE` | `/admin/products/{id}` | `ROLE_ADMIN` | Remove inappropriate listing |
| `GET` | `/admin/reports` | `ROLE_ADMIN` | View reported listings |
| `PUT` | `/admin/reports/{id}` | `ROLE_ADMIN` | Update report status / take action |
