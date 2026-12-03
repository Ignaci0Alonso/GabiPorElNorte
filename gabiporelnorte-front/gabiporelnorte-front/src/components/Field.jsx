// Campo de formulario reutilizable: label + input/textarea
export default function Field({ label, textarea = false, ...props }) {
  const Input = textarea ? 'textarea' : 'input'
  return (
    <label className="flex flex-col gap-1 text-left text-sm">
      <span>{label}{props.required && ' *'}</span>
      <Input className="rounded border border-gray-300 px-3 py-2 text-base" rows={textarea ? 5 : undefined} {...props} />
    </label>
  )
}
