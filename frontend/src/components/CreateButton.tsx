type Props = {
  onClick: () => void;
  disabled?: boolean;
};

export function CreateButton({ onClick, disabled }: Props) {
  return (
    <button
      type="button"
      className="create"
      onClick={onClick}
      disabled={disabled}
    >
      <span className="create__plus" aria-hidden>
        +
      </span>
      <span className="create__label">Create payment session</span>
    </button>
  );
}
