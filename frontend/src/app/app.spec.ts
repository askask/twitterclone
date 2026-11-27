import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { Subject } from 'rxjs';
import { PostControllerService, PostView } from '../api';
import { App } from './app';
import { AuthService } from './auth/auth.service';

describe('App', () => {
  let latestPosts: Subject<PostView[]>;
  let olderPosts: Subject<PostView[]>;
  let getPostsBeforeId: ReturnType<typeof vi.fn>;
  let login: ReturnType<typeof vi.fn>;

  beforeEach(async () => {
    latestPosts = new Subject<PostView[]>();
    olderPosts = new Subject<PostView[]>();
    getPostsBeforeId = vi.fn(() => olderPosts.asObservable());
    login = vi.fn();

    await TestBed.configureTestingModule({
      imports: [App],
      providers: [
        provideRouter([]),
        {
          provide: PostControllerService,
          useValue: {
            getLatestPosts: vi.fn(() => latestPosts.asObservable()),
            getPostsBeforeId,
          },
        },
        { provide: AuthService, useValue: { login } },
      ],
    })
      .compileComponents();
  });

  function createFixture(): ComponentFixture<App> {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    return fixture;
  }

  function createPost(id: number, text: string): PostView {
    return {
      id,
      author: { name: 'ada' },
      createdAt: new Date('2024-01-02T03:04:05.000Z'),
      text,
    } as PostView;
  }

  it('should create the app', () => {
    expect(createFixture().componentInstance).toBeTruthy();
  });

  it('should show a loading indicator while posts are pending', () => {
    const fixture = createFixture();

    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Loading posts...');
  });

  it('should render posts returned by the service', () => {
    const fixture = createFixture();
    latestPosts.next([createPost(1, 'A thoughtful post')]);
    fixture.detectChanges();

    const element = fixture.nativeElement as HTMLElement;
    expect(element.textContent).toContain('@ada');
    expect(element.textContent).toContain('A thoughtful post');
    expect(element.textContent).not.toContain('Loading posts...');
  });

  it('should show an empty state when there are no posts', () => {
    const fixture = createFixture();
    latestPosts.next([]);
    fixture.detectChanges();

    const element = fixture.nativeElement as HTMLElement;
    expect(element.textContent).toContain('No posts yet.');
    expect(element.textContent).not.toContain('Load more');
  });

  it('should show an error when posts cannot be loaded', () => {
    const fixture = createFixture();
    latestPosts.error(new Error('Request failed'));
    fixture.detectChanges();

    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Posts could not be loaded');
  });

  it('should load posts before the last displayed post', () => {
    const fixture = createFixture();
    latestPosts.next([createPost(1, 'First post'), createPost(2, 'Second post')]);
    fixture.detectChanges();

    const loadMoreButton = Array.from((fixture.nativeElement as HTMLElement).querySelectorAll('button'))
      .find((button) => button.textContent?.includes('Load more'));
    loadMoreButton?.click();
    fixture.detectChanges();

    expect(getPostsBeforeId).toHaveBeenCalledWith(2);
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Loading posts...');

    olderPosts.next([createPost(3, 'Third post')]);
    fixture.detectChanges();

    const element = fixture.nativeElement as HTMLElement;
    expect(element.textContent).toContain('Third post');
    expect(element.textContent).not.toContain('Loading posts...');
  });

  it('should log in when the login button is clicked', () => {
    const fixture = createFixture();
    const loginButton = Array.from((fixture.nativeElement as HTMLElement).querySelectorAll('button'))
      .find((button) => button.textContent?.includes('Login'));

    loginButton?.click();

    expect(login).toHaveBeenCalledOnce();
  });
});
