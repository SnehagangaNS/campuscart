import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { ImagePlus, UploadCloud } from 'lucide-react';
import { categoryService, productService } from '../../services/campusCartServices';
import { useToast } from '../../context/ToastContext';
import { PRODUCT_CONDITIONS } from '../../utils/constants';
import { extractErrorMessage } from '../../utils/formatters';
import { validateProductForm } from '../../utils/validators';
import { ErrorAlert, LoadingSpinner } from '../../components/common/UIPrimitives';

export default function SellProductPage() {
  const { id } = useParams();
  const isEdit = Boolean(id);
  const navigate = useNavigate();
  const { showToast } = useToast();

  const [categories, setCategories] = useState([]);
  const [form, setForm] = useState({
    title: '',
    categoryId: '',
    description: '',
    price: '',
    originalPrice: '',
    condition: 'GOOD',
  });
  const [files, setFiles] = useState([]);
  const [fieldErrors, setFieldErrors] = useState({});
  const [serverError, setServerError] = useState('');
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    const init = async () => {
      try {
        const cats = await categoryService.getAll();
        setCategories(cats);
        if (isEdit) {
          const product = await productService.getById(id);
          setForm({
            title: product.title,
            categoryId: String(product.categoryId),
            description: product.description,
            price: String(product.price),
            originalPrice: product.originalPrice ? String(product.originalPrice) : '',
            condition: product.condition,
          });
        } else if (cats.length > 0) {
          setForm((prev) => ({ ...prev, categoryId: String(cats[0].id) }));
        }
      } catch (err) {
        setServerError(extractErrorMessage(err));
      } finally {
        setLoading(false);
      }
    };
    init();
  }, [id, isEdit]);

  const handleFileChange = (e) => {
    const selected = Array.from(e.target.files || []);
    const valid = [];
    for (const file of selected) {
      if (!['image/jpeg', 'image/jpg', 'image/png', 'image/webp'].includes(file.type)) {
        setServerError('Only JPG, JPEG, PNG, and WEBP images are allowed.');
        return;
      }
      if (file.size > 5 * 1024 * 1024) {
        setServerError('Each image must be 5 MB or smaller.');
        return;
      }
      valid.push(file);
    }
    setServerError('');
    setFiles(valid.slice(0, 5));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setServerError('');
    const errors = validateProductForm(form);
    if (!isEdit && files.length === 0) {
      errors.images = 'Please upload at least one product photo.';
    }
    if (Object.keys(errors).length > 0) {
      setFieldErrors(errors);
      return;
    }

    const payload = {
      title: form.title.trim(),
      description: form.description.trim(),
      price: Number(form.price),
      originalPrice: form.originalPrice ? Number(form.originalPrice) : null,
      condition: form.condition,
      categoryId: Number(form.categoryId),
    };

    setSubmitting(true);
    try {
      const saved = isEdit
        ? await productService.update(id, payload, files)
        : await productService.create(payload, files);
      showToast(isEdit ? 'Listing updated!' : 'Your item is now live on Campus Cart!');
      navigate(`/products/${saved.id}`);
    } catch (err) {
      setServerError(extractErrorMessage(err));
    } finally {
      setSubmitting(false);
    }
  };

  if (loading) return <LoadingSpinner label="Preparing listing form..." />;

  return (
    <div className="mx-auto max-w-2xl px-4 py-8 sm:px-6">
      <div className="card p-6 sm:p-8">
        <div className="flex items-center gap-3">
          <div className="flex h-11 w-11 items-center justify-center rounded-xl bg-teal-50 text-teal-700">
            <ImagePlus className="h-5 w-5" />
          </div>
          <div>
            <h1 className="text-xl font-bold text-slate-900">
              {isEdit ? 'Edit Product Listing' : 'Sell on Campus Cart'}
            </h1>
            <p className="text-sm text-slate-500">
              List your item for fellow students on campus with zero fees
            </p>
          </div>
        </div>

        {serverError && (
          <div className="mt-5">
            <ErrorAlert message={serverError} />
          </div>
        )}

        <form onSubmit={handleSubmit} className="mt-6 space-y-5">
          <div>
            <label className="mb-1 block text-xs font-semibold text-slate-700">Product Name</label>
            <input
              value={form.title}
              onChange={(e) => {
                setForm({ ...form, title: e.target.value });
                setFieldErrors({ ...fieldErrors, title: '' });
              }}
              placeholder="e.g., Casio fx-991EX Scientific Calculator"
              className="input-field"
            />
            {fieldErrors.title && <p className="mt-1 text-xs text-red-600">{fieldErrors.title}</p>}
          </div>

          <div className="grid gap-4 sm:grid-cols-2">
            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-700">Category</label>
              <select
                value={form.categoryId}
                onChange={(e) => setForm({ ...form, categoryId: e.target.value })}
                className="input-field"
              >
                {categories.map((c) => (
                  <option key={c.id} value={c.id}>
                    {c.name}
                  </option>
                ))}
              </select>
            </div>

            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-700">Condition</label>
              <select
                value={form.condition}
                onChange={(e) => setForm({ ...form, condition: e.target.value })}
                className="input-field"
              >
                {PRODUCT_CONDITIONS.map((c) => (
                  <option key={c.value} value={c.value}>
                    {c.label}
                  </option>
                ))}
              </select>
            </div>
          </div>

          <div className="grid gap-4 sm:grid-cols-2">
            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-700">
                Selling Price (₹)
              </label>
              <input
                type="number"
                min="1"
                value={form.price}
                onChange={(e) => {
                  setForm({ ...form, price: e.target.value });
                  setFieldErrors({ ...fieldErrors, price: '' });
                }}
                placeholder="e.g., 450"
                className="input-field"
              />
              {fieldErrors.price && <p className="mt-1 text-xs text-red-600">{fieldErrors.price}</p>}
            </div>

            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-700">
                Original Price (₹, Optional)
              </label>
              <input
                type="number"
                min="1"
                value={form.originalPrice}
                onChange={(e) => {
                  setForm({ ...form, originalPrice: e.target.value });
                  setFieldErrors({ ...fieldErrors, originalPrice: '' });
                }}
                placeholder="e.g., 1295"
                className="input-field"
              />
              {fieldErrors.originalPrice && (
                <p className="mt-1 text-xs text-red-600">{fieldErrors.originalPrice}</p>
              )}
            </div>
          </div>

          <div>
            <label className="mb-1 block text-xs font-semibold text-slate-700">Description</label>
            <textarea
              rows={4}
              value={form.description}
              onChange={(e) => {
                setForm({ ...form, description: e.target.value });
                setFieldErrors({ ...fieldErrors, description: '' });
              }}
              placeholder="Describe item condition, usage duration, and any included accessories..."
              className="input-field"
            />
            {fieldErrors.description && (
              <p className="mt-1 text-xs text-red-600">{fieldErrors.description}</p>
            )}
          </div>

          <div>
            <label className="mb-1 block text-xs font-semibold text-slate-700">
              Product Images {isEdit ? '(optional to add more)' : '(up to 5 photos, max 5MB each)'}
            </label>
            <label className="flex cursor-pointer flex-col items-center justify-center rounded-2xl border-2 border-dashed border-slate-300 bg-stone-50 p-6 text-center transition hover:border-teal-600">
              <UploadCloud className="h-8 w-8 text-teal-700" />
              <span className="mt-2 text-sm font-medium text-slate-700">
                Click to select JPG, PNG, or WEBP images
              </span>
              <input
                type="file"
                accept=".jpg,.jpeg,.png,.webp"
                multiple
                onChange={handleFileChange}
                className="hidden"
              />
            </label>
            {files.length > 0 && (
              <p className="mt-2 text-xs font-medium text-teal-700">
                Selected {files.length} {files.length === 1 ? 'file' : 'files'}:{' '}
                {files.map((f) => f.name).join(', ')}
              </p>
            )}
            {fieldErrors.images && (
              <p className="mt-1 text-xs text-red-600">{fieldErrors.images}</p>
            )}
          </div>

          <button type="submit" disabled={submitting} className="btn-primary w-full py-3">
            {submitting
              ? isEdit
                ? 'Saving Changes...'
                : 'Publishing Listing...'
              : isEdit
                ? 'Update Listing'
                : 'Publish Listing'}
          </button>
        </form>
      </div>
    </div>
  );
}
