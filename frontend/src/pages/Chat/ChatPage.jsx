import { useCallback, useEffect, useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { MessageSquare, Send } from 'lucide-react';
import { chatService } from '../../services/campusCartServices';
import { useAuth } from '../../context/AuthContext';
import { useToast } from '../../context/ToastContext';
import { extractErrorMessage, formatDateTime, resolveImageUrl } from '../../utils/formatters';
import { EmptyState, ErrorAlert, LoadingSpinner } from '../../components/common/UIPrimitives';

export default function ChatPage() {
  const { user } = useAuth();
  const { showToast } = useToast();
  const [searchParams, setSearchParams] = useSearchParams();

  const [conversations, setConversations] = useState([]);
  const [activeId, setActiveId] = useState(
    searchParams.get('conversationId') ? Number(searchParams.get('conversationId')) : null
  );
  const [messages, setMessages] = useState([]);
  const [draft, setDraft] = useState('');
  const [loading, setLoading] = useState(true);
  const [sending, setSending] = useState(false);
  const [error, setError] = useState('');

  const loadConversations = useCallback(async () => {
    try {
      const list = await chatService.getConversations();
      setConversations(list);
      if (!activeId && list.length > 0) {
        setActiveId(list[0].id);
      }
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, [activeId]);

  const loadMessages = useCallback(async (convId) => {
    if (!convId) return;
    try {
      const msgs = await chatService.getMessages(convId);
      setMessages(msgs);
      setConversations((prev) =>
        prev.map((c) => (c.id === convId ? { ...c, unreadCount: 0 } : c))
      );
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  }, [showToast]);

  useEffect(() => {
    loadConversations();
  }, [loadConversations]);

  useEffect(() => {
    if (!activeId) return;
    loadMessages(activeId);
    const interval = setInterval(() => {
      loadMessages(activeId);
    }, 4000);
    return () => clearInterval(interval);
  }, [activeId, loadMessages]);

  const handleSelectConversation = (convId) => {
    setActiveId(convId);
    setSearchParams({ conversationId: String(convId) });
  };

  const handleSend = async (e) => {
    e.preventDefault();
    if (!draft.trim() || !activeId) return;
    setSending(true);
    try {
      const sent = await chatService.sendMessage(activeId, draft.trim());
      setMessages((prev) => [...prev, sent]);
      setDraft('');
      loadConversations();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    } finally {
      setSending(false);
    }
  };

  if (loading) return <LoadingSpinner label="Loading campus messages..." />;

  const activeConv = conversations.find((c) => c.id === activeId);

  return (
    <div className="mx-auto max-w-6xl px-4 py-8 sm:px-6 lg:px-8">
      <h1 className="text-2xl font-bold text-slate-900">Campus Chats</h1>
      <p className="text-sm text-slate-500">
        Coordinate product questions and campus meetups directly with buyers and sellers.
      </p>

      {error && (
        <div className="mt-4">
          <ErrorAlert message={error} onRetry={loadConversations} />
        </div>
      )}

      {conversations.length === 0 ? (
        <div className="mt-6">
          <EmptyState
            title="No conversations yet"
            description="Open any product listing and click Contact Seller to start chatting."
            action={
              <Link to="/browse" className="btn-primary">
                Browse Products
              </Link>
            }
          />
        </div>
      ) : (
        <div className="card mt-6 grid overflow-hidden md:grid-cols-12 min-h-[540px]">
          {/* Conversation List */}
          <div className="border-b border-slate-200 md:col-span-4 md:border-b-0 md:border-r">
            <div className="border-b border-slate-100 px-4 py-3 text-xs font-semibold uppercase tracking-wider text-slate-500">
              Conversations ({conversations.length})
            </div>
            <div className="divide-y divide-slate-100 max-h-[500px] overflow-y-auto">
              {conversations.map((conv) => (
                <button
                  key={conv.id}
                  onClick={() => handleSelectConversation(conv.id)}
                  className={`flex w-full items-start gap-3 p-4 text-left transition hover:bg-slate-50 ${
                    conv.id === activeId ? 'bg-teal-50/70' : ''
                  }`}
                >
                  <img
                    src={resolveImageUrl(conv.productImageUrl) || ''}
                    alt={conv.productTitle}
                    className="h-11 w-11 shrink-0 rounded-xl bg-slate-100 object-cover"
                  />
                  <div className="min-w-0 flex-1">
                    <div className="flex items-center justify-between gap-2">
                      <p className="truncate text-sm font-semibold text-slate-900">
                        {conv.otherStudentName}
                      </p>
                      {conv.unreadCount > 0 && (
                        <span className="rounded-full bg-teal-700 px-2 py-0.5 text-[10px] font-bold text-white">
                          {conv.unreadCount}
                        </span>
                      )}
                    </div>
                    <p className="truncate text-xs font-medium text-teal-700">
                      {conv.productTitle}
                    </p>
                    {conv.lastMessage && (
                      <p className="mt-0.5 truncate text-xs text-slate-500">{conv.lastMessage}</p>
                    )}
                  </div>
                </button>
              ))}
            </div>
          </div>

          {/* Active Thread */}
          <div className="flex flex-col md:col-span-8">
            {activeConv ? (
              <>
                <div className="flex items-center justify-between border-b border-slate-200 px-5 py-3.5 bg-stone-50">
                  <div>
                    <p className="text-sm font-bold text-slate-900">
                      {activeConv.otherStudentName}
                      <span className="ml-2 text-xs font-normal text-slate-500">
                        ({activeConv.otherStudentDepartment})
                      </span>
                    </p>
                    <Link
                      to={`/products/${activeConv.productId}`}
                      className="text-xs font-medium text-teal-700 hover:underline"
                    >
                      {activeConv.productTitle}
                    </Link>
                  </div>
                </div>

                <div className="flex-1 space-y-3 overflow-y-auto p-5 max-h-[390px] bg-stone-50/40">
                  {messages.length === 0 ? (
                    <div className="flex h-full items-center justify-center text-sm text-slate-400">
                      <MessageSquare className="mr-2 h-4 w-4" />
                      Send a message to start the conversation.
                    </div>
                  ) : (
                    messages.map((msg) => {
                      const isMine = msg.senderId === user?.id;
                      return (
                        <div
                          key={msg.id}
                          className={`flex flex-col ${isMine ? 'items-end' : 'items-start'}`}
                        >
                          <div
                            className={`max-w-[78%] rounded-2xl px-4 py-2.5 text-sm shadow-sm ${
                              isMine
                                ? 'bg-teal-700 text-white'
                                : 'border border-slate-200 bg-white text-slate-900'
                            }`}
                          >
                            <p className="whitespace-pre-wrap">{msg.content}</p>
                          </div>
                          <span className="mt-1 text-[10px] text-slate-400">
                            {msg.senderName.split(' ')[0]} · {formatDateTime(msg.createdAt)}
                          </span>
                        </div>
                      );
                    })
                  )}
                </div>

                <form
                  onSubmit={handleSend}
                  className="flex items-center gap-2 border-t border-slate-200 bg-white p-3.5"
                >
                  <input
                    value={draft}
                    onChange={(e) => setDraft(e.target.value)}
                    placeholder="Write a message about pickup time or product details..."
                    className="input-field flex-1"
                  />
                  <button type="submit" disabled={sending || !draft.trim()} className="btn-primary">
                    <Send className="h-4 w-4" />
                    Send
                  </button>
                </form>
              </>
            ) : (
              <div className="flex flex-1 items-center justify-center text-sm text-slate-400">
                Select a conversation to view messages
              </div>
            )}
          </div>
        </div>
      )}
    </div>
  );
}
