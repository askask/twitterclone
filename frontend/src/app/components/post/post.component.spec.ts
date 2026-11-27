import { ComponentFixture, TestBed } from '@angular/core/testing';
import { PostComponent } from './post.component';

describe('Post', () => {
  let component: PostComponent;
  let fixture: ComponentFixture<PostComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PostComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(PostComponent);
    fixture.componentRef.setInput('post', {});
    fixture.detectChanges();
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should render the post author, creation date, and text', () => {
    const createdAt = new Date('2024-01-02T03:04:05.000Z');
    fixture.componentRef.setInput('post', {
      author: { name: 'ada' },
      createdAt,
      text: 'A thoughtful post',
    });
    fixture.detectChanges();

    const element = fixture.nativeElement as HTMLElement;
    expect(element.querySelector('.author')?.textContent).toBe('@ada');
    expect(element.querySelector('.timestamp')?.textContent).toBe(createdAt.toString());
    expect(element.textContent).toContain('A thoughtful post');
  });

  it('should render without optional post fields', () => {
    fixture.componentRef.setInput('post', {});
    fixture.detectChanges();

    const element = fixture.nativeElement as HTMLElement;
    expect(element.querySelector('.author')?.textContent).toBe('@');
    expect(element.querySelector('.timestamp')?.textContent).toBe('');
    expect(element.textContent).not.toContain('undefined');
  });

  it('should render updated content when the post input changes', () => {
    fixture.componentRef.setInput('post', {
      author: { name: 'First author' },
      text: 'First post',
    });
    fixture.detectChanges();

    fixture.componentRef.setInput('post', {
      author: { name: 'Second author' },
      text: 'Second post',
    });
    fixture.detectChanges();

    const element = fixture.nativeElement as HTMLElement;
    expect(element.textContent).toContain('@Second author');
    expect(element.textContent).toContain('Second post');
    expect(element.textContent).not.toContain('First author');
    expect(element.textContent).not.toContain('First post');
  });

  it('should render post text as text rather than HTML', () => {
    const text = '<img src=x onerror=alert(1)>';
    fixture.componentRef.setInput('post', { text });
    fixture.detectChanges();

    const element = fixture.nativeElement as HTMLElement;
    expect(element.textContent).toContain(text);
    expect(element.querySelector('img')).toBeNull();
  });
});
